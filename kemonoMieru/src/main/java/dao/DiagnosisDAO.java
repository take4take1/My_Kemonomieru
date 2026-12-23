package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import model.Diagnosis;

public class DiagnosisDAO {

	// 全ユーザーの動物別診断傾向（0件の動物も含む）を保持するDTO（データ転送オブジェクト）
	public static class AnimalTrend {
		private int animalId;
		private String animalName;
		private String imagePath;
		private int totalScore;
		private int count;
		private double percentage;

		public int getAnimalId() {
			return animalId;
		}

		public void setAnimalId(int animalId) {
			this.animalId = animalId;
		}

		public String getAnimalName() {
			return animalName;
		}

		public void setAnimalName(String animalName) {
			this.animalName = animalName;
		}

		public String getImagePath() {
			return imagePath;
		}

		public void setImagePath(String imagePath) {
			this.imagePath = imagePath;
		}

		public int getTotalScore() {
			return totalScore;
		}

		public void setTotalScore(int totalScore) {
			this.totalScore = totalScore;
		}

		public int getCount() {
			return count;
		}

		public void setCount(int count) {
			this.count = count;
		}

		public double getPercentage() {
			return percentage;
		}

		public void setPercentage(double percentage) {
			this.percentage = percentage;
		}
	}

	// データベース接続に使用する情報
	private final String JDBC_URL = "jdbc:mysql://localhost/keg_db";
	// private static final String JDBC_URL = "jdbc:mysql://192.168.1.28/keg_db";
	private final String DB_USER = "keg_user";
	private final String DB_PASS = "keg_pass";

	// 合計点に対応する動物IDを検索する（ANIMALS.TOTAL_SCORE = totalScore）
	public int findAnimalIdByTotalScore(int totalScore) {

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException("JDBCドライバを読み込めませんでした");
		}

		String sql = "SELECT ANIMAL_ID FROM animals WHERE TOTAL_SCORE = ?";
		try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
				PreparedStatement pStmt = conn.prepareStatement(sql)) {
			pStmt.setInt(1, totalScore);
			try (ResultSet rs = pStmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("ANIMAL_ID");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return -1;
		}
		return -1;
	}

	// 診断結果を保存し、採番されたDIAGNOSIS_IDを返す（失敗時は-1）
	public long insertDiagnosis(Diagnosis diagnosis) {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException("JDBCドライバを読み込めませんでした");
		}

		String sql = "INSERT INTO diagnosis ("
				+ "USER_ID, ANIMAL_ID, "
				+ "ANSWER1, ANSWER2, ANSWER3, "
				+ "SCORE1, SCORE2, SCORE3, "
				+ "TOTAL_SCORE, DIAGNOSED_AT"
				+ ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		Connection conn = null;
		try {
			conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
			conn.setAutoCommit(false);

			try (PreparedStatement pStmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
				pStmt.setInt(1, diagnosis.getUserId());
				pStmt.setInt(2, diagnosis.getAnimalId());
				pStmt.setString(3, diagnosis.getAnswer1());
				pStmt.setString(4, diagnosis.getAnswer2());
				pStmt.setString(5, diagnosis.getAnswer3());
				pStmt.setInt(6, diagnosis.getScore1());
				pStmt.setInt(7, diagnosis.getScore2());
				pStmt.setInt(8, diagnosis.getScore3());
				pStmt.setInt(9, diagnosis.getTotalScore());
				
				// 日本時間で診断日時を取得
				LocalDateTime diagnosedAt =
				        LocalDateTime.now(ZoneId.of("Asia/Tokyo"));

				// 診断日時をデータベースに登録
				pStmt.setObject(10, diagnosedAt);

				int affected = pStmt.executeUpdate();
				if (affected == 0) {
					conn.rollback();
					return -1L;
				}

				long generatedId = -1L;
				try (ResultSet keys = pStmt.getGeneratedKeys()) {
					if (keys.next()) {
						generatedId = keys.getLong(1);
						diagnosis.setDiagnosisId(generatedId);
					}
				}

				conn.commit();
				return generatedId;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException rollbackEx) {
					rollbackEx.printStackTrace();
				}
			}
			return -1L;
		} finally {
			if (conn != null) {
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException closeEx) {
					closeEx.printStackTrace();
				}
			}
		}
	}

	// 診断IDを指定して診断結果（動物情報を含む）を取得する
	public Diagnosis findById(long diagnosisId) {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException("JDBCドライバを読み込めませんでした");
		}

		String sql = "SELECT d.DIAGNOSIS_ID, d.USER_ID, d.ANIMAL_ID, "
				+ "d.ANSWER1, d.ANSWER2, d.ANSWER3, "
				+ "d.SCORE1, d.SCORE2, d.SCORE3, "
				+ "d.TOTAL_SCORE, d.DIAGNOSED_AT, "
				+ "a.ANIMAL_NAME, a.DESCRIPTION, a.IMAGE_PATH "
				+ "FROM diagnosis d "
				+ "INNER JOIN animals a ON d.ANIMAL_ID = a.ANIMAL_ID "
				+ "WHERE d.DIAGNOSIS_ID = ?";

		try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
				PreparedStatement pStmt = conn.prepareStatement(sql)) {

			pStmt.setLong(1, diagnosisId);

			try (ResultSet rs = pStmt.executeQuery()) {
				if (rs.next()) {
					return mapDiagnosisRow(rs);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
		return null;
	}

	// ログイン中ユーザーの診断履歴をDIAGNOSED_AT降順で取得する
	public List<Diagnosis> findByUserIdOrderByDiagnosedAtDesc(int userId) {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException("JDBCドライバを読み込めませんでした");
		}

		List<Diagnosis> diagnosisList = new ArrayList<Diagnosis>();
		String sql = "SELECT d.DIAGNOSIS_ID, d.USER_ID, d.ANIMAL_ID, "
				+ "d.ANSWER1, d.ANSWER2, d.ANSWER3, "
				+ "d.SCORE1, d.SCORE2, d.SCORE3, "
				+ "d.TOTAL_SCORE, d.DIAGNOSED_AT, "
				+ "a.ANIMAL_NAME, a.DESCRIPTION, a.IMAGE_PATH "
				+ "FROM diagnosis d "
				+ "INNER JOIN animals a ON d.ANIMAL_ID = a.ANIMAL_ID "
				+ "WHERE d.USER_ID = ? "
				+ "ORDER BY d.DIAGNOSED_AT DESC, d.DIAGNOSIS_ID DESC";

		try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
				PreparedStatement pStmt = conn.prepareStatement(sql)) {

			pStmt.setInt(1, userId);

			try (ResultSet rs = pStmt.executeQuery()) {
				while (rs.next()) {
					diagnosisList.add(mapDiagnosisRow(rs));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
		return diagnosisList;
	}

	// 全ユーザーの動物別診断傾向（0件の動物も含む）を取得する
	public List<AnimalTrend> findAllAnimalTrends() {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException("JDBCドライバを読み込めませんでした");
		}

		List<AnimalTrend> trends = new ArrayList<AnimalTrend>();
		String sql = "SELECT a.ANIMAL_ID, a.ANIMAL_NAME, a.IMAGE_PATH, a.TOTAL_SCORE, "
				+ "COUNT(d.DIAGNOSIS_ID) AS DIAG_COUNT "
				+ "FROM animals a "
				+ "LEFT JOIN diagnosis d ON a.ANIMAL_ID = d.ANIMAL_ID "
				+ "GROUP BY a.ANIMAL_ID, a.ANIMAL_NAME, a.IMAGE_PATH, a.TOTAL_SCORE "
				+ "ORDER BY a.TOTAL_SCORE ASC, a.ANIMAL_ID ASC";

		int totalDiagnosisCount = 0;

		try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
				PreparedStatement pStmt = conn.prepareStatement(sql);
				ResultSet rs = pStmt.executeQuery()) {

			while (rs.next()) {
				AnimalTrend trend = new AnimalTrend();
				int count = rs.getInt("DIAG_COUNT");
				trend.setAnimalId(rs.getInt("ANIMAL_ID"));
				trend.setAnimalName(rs.getString("ANIMAL_NAME"));
				trend.setImagePath(rs.getString("IMAGE_PATH"));
				trend.setTotalScore(rs.getInt("TOTAL_SCORE"));
				trend.setCount(count);
				trends.add(trend);
				totalDiagnosisCount += count;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}

		for (AnimalTrend trend : trends) {
			if (totalDiagnosisCount == 0) {
				trend.setPercentage(0.0);
			} else {
				double pct = ((double) trend.getCount() / totalDiagnosisCount) * 100.0;
				trend.setPercentage(pct);
			}
		}

		return trends;
	}

	private Diagnosis mapDiagnosisRow(ResultSet rs) throws SQLException {
		Diagnosis d = new Diagnosis();
		d.setDiagnosisId(rs.getLong("DIAGNOSIS_ID"));
		d.setUserId(rs.getInt("USER_ID"));
		d.setAnimalId(rs.getInt("ANIMAL_ID"));
		d.setAnswer1(rs.getString("ANSWER1"));
		d.setAnswer2(rs.getString("ANSWER2"));
		d.setAnswer3(rs.getString("ANSWER3"));
		d.setScore1(rs.getInt("SCORE1"));
		d.setScore2(rs.getInt("SCORE2"));
		d.setScore3(rs.getInt("SCORE3"));
		d.setTotalScore(rs.getInt("TOTAL_SCORE"));

		// DATETIME型の診断日時をそのまま取得
		LocalDateTime diagnosedAt =
		        rs.getObject("DIAGNOSED_AT", LocalDateTime.class);

		if (diagnosedAt != null) {
		    d.setDiagnosedAt(diagnosedAt);
		}

		d.setAnimalName(rs.getString("ANIMAL_NAME"));
		d.setDescription(rs.getString("DESCRIPTION"));
		d.setImagePath(rs.getString("IMAGE_PATH"));
		return d;
	}
}
