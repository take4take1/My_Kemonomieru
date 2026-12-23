# ケモノミエール 🐾

いくつかの質問に答えるだけで、あなたの性格やタイプにぴったりな動物を診断するWebアプリケーションです。

![QRコード](./docs/qrcode.png)

[![QRコード](./docs/qrcode.png)](http://16.208.179.149/kemonoMieru/)
接続用URL：http://16.208.179.149/kemonoMieru/

## 📖 概要
「ケモノミエール」は、ユーザーが複数の選択肢から回答を選ぶことで診断結果を判定・表示し、過去の診断履歴の確認なども行える動物診断システムです。職業訓練のアップ加古川校Java+Pythonプログラミング実践コースのグループワークで設計・実装を行いました。

## ✨ 主な機能
- ユーザー登録・ログイン機能：ユーザーアカウントの作成および認証
- 動物診断機能：複数の質問に対する回答をもとに、該当する動物タイプを判定
- 診断結果表示：診断された動物の特徴や解説の表示
- 診断履歴機能：過去の診断結果の保存・閲覧

## 🛠 使用技術
- 開発言語：Java、JSP、HTML、CSS、JavaScript
- Webフレームワーク / API：Jakarta Servlet / JSP
- データベース：MySQL
- 開発環境：Eclipse IDE for Java Developers (includes Incubating components)Version: 2026-09 (4.41.0)
- 実行環境：Apache Tomcat11_Java25
- 設計・管理ツール：A5:SQL Mk-2（テーブル）、draw.io（図）

## 🏗 アーキテクチャ・設計概要
MVCモデルおよびDAOパターンを採用し、画面表示（JSP）、制御（Servlet）、データアクセス（DAO）の責務を分離しています。

### 主要パッケージ・クラス構成
1. Servlet
- DiagnosisServlet
- LoginServlet
- LogoutServlet
- QuestionServlet
- ResultServlet
- TopServlet
2. Model
- Animal
- Choice
- Diagnosis
- Question
- User
3. DAO
- AnimalDAO
- ChoiceDAO
- DiagnosisDAO
- QuestionDAO
- UserDAO

### JSP
- login
- top
- question
- result

### データベース構成
- users：ユーザー情報
- questions：診断用の質問マスタ
- choices：質問に対する選択肢およびスコア情報
- animals：診断結果となる動物マスタ
- diagnoses：ユーザーごとの診断履歴

## 🚀 環境構築・実行手順
1. リポジトリのクローン
Bash
git clone https://github.com/your-username/kemonomieru.git

2. データベースのセットアップ
- MySQLを起動し、データベースを作成します。
- sql/ ディレクトリ内のDDL・初期データ投入用SQLを実行し、テーブルとマスタデータを作成します。
- DAOまたは接続管理クラス内のDB接続情報（URL、ユーザー名、パスワード）を環境に合わせて設定します。

3. アプリケーションの起動
- Eclipseに動的Webプロジェクトとしてインポートします。
- 文字コードが UTF-8 に設定されていることを確認します。
- Tomcatサーバーにデプロイして起動し、ブラウザで http://localhost:8080/kemonomieru/ にアクセスします。

## 📄 ドキュメント
本プロジェクトでは、実装とあわせて以下の設計ドキュメントを作成しています。
- システム要件定義書
- システム設計書（クラス図・テーブル定義書・クラス定義書）
