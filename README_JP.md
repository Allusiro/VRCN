<div align="center">

# <img src="image/Logo.png" width="50" height="50" alt="VRCN logo"/> VRCN

**言語 / Languages / 语言:**<br>
[English](README.md) · [中文](README_ZH.md) · [日本語](README_JP.md)

[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat&labelColor=6e6e73)](https://opensource.org/licenses/MIT)
[![GitHub release](https://img.shields.io/github/release/Allusiro/VRCN.svg?style=flat&labelColor=6e6e73)](https://github.com/Allusiro/VRCN/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Allusiro/VRCN/total?style=flat&labelColor=6e6e73&color=6451f1)](https://github.com/Allusiro/VRCN/releases/latest)
[![Android](https://img.shields.io/badge/Android-APK-blue.svg?style=flat&labelColor=6e6e73)](https://github.com/Allusiro/VRCN/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-blue.svg?style=flat&labelColor=6e6e73&logo=kotlin)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.10.3-blue.svg?style=flat&labelColor=6e6e73)](https://www.jetbrains.com/lp/compose-multiplatform/)

## VRChat をポケットに

<div align="center">
  <img src="docs/介绍页/img/screens/android-home-light.webp" width="300" alt="Android 端末の VRCN ホーム画面。フレンドがいるワールドとインスタンスが場所別に並ぶ"/>
  <img src="docs/介绍页/img/screens/android-notifications.webp" width="300" alt="VRCN の通知設定。Boop 通知、フレンドリクエスト、グループ通知、バックグラウンド監視のトグル"/>
</div>

VRCN は Android 向けの VRChat コンパニオンアプリです。大切な人と場所へワンタップで届きます。誰がオンラインでどこにいるのかを確認し、流れ込む前に正しいインスタンスへ入り、画廊や待ち合わせカードもポケットに携帯できます。

- **みんなの居場所がすぐわかる** —— ホームは場所ごとにフレンドを整理。参加する価値のあるワールドがスクロール一回分の距離にあります。
- **ノックを逃さない** —— バックグラウンド監視がフレンドの状態、Boop、リクエスト、グループイベントを追い続け、アプリ終了中もシステム通知で知らせます。
- **切り替えずに操作できる** —— インスタンスへの移動、自己招待、Boop 送信、リクエストの承認までスマートフォン上で完結します。
- **コンテンツを持ち歩く** —— 写真を VRChat ギャラリーへ投稿し、ゲーム内スクリーンショットを端末へ保存し、元の画像をそのまま共有できます。
- **対面のときに charakter的に** —— 全身表示の待ち合わせカードにアバター、ステータス、言語、プロフィール QR コードまで。
- **アプリ内更新** —— 新バージョンはアプリ内からダウンロードして導入。APK を自分で探す必要はありません。

[最新版をダウンロード](https://github.com/Allusiro/VRCN/releases/latest) · [すべてのリリース](https://github.com/Allusiro/VRCN/releases) · [プライバシーポリシー](privacy-policy.md)

</div>

## 主な機能

### ソーシャルグラフと共有の履歴

- **場所別のフレンド一覧**：仲間をいる場所ごとに一覧表示し、ワールドやインスタンスへそのまま移動できます。
- **フレンドの履歴**：プロフィールからオンライン／オフライン、ワールドの移動、ステータスや一言の変更を振り返れます。
- **一緒に過ごした時間**：最後に会った日、会った回数、累計プレイ時間を確認できます。
- **共通の緣**：プロフィール画面を離れずに、共通のフレンドやグループを見つけられます。

<div align="center">
  <img src="docs/介绍页/img/screens/android-network.webp" width="300" alt="VRCN のフレンドネットワーク図。フレンド同士のつながりを表示"/>
</div>

> アクティビティと過ごした時間の記録は、VRCN が起動中に観測した範囲に限られます。バックグラウンド監視を有効にすると、アプリが背後にある間も観測は続きます。VRChat アカウント全体の履歴ではありません。

### モバイルのショートカットとゲーム内操作

- **クリップボード認識**：ユーザー、ワールド、グループ、アバターの URL をコピーし、VRCN に戻って確認すれば直接ジャンプします。
- **vrchat.com のリンクを VRCN で開く**：Android 12 以降は VRCN のアプリ情報 → **既定のアプリ** → **リンクを追加** に `vrchat.com` と `www.vrchat.com` を追加してください。以後そのリンクはブラウザではなく VRCN で開きます。
- **ネイティブ共有**：公開プロフィールのリンクを Android の共有シートから送れます。
- **すぐ動く**：フレンドのインスタンス確認、自己招待、Boop の送信、フレンドリクエストや招待への対応。

### スマートフォンと VRChat+ ギャラリーの双方向連携

- **スマートフォンから VRChat**：端末の画像を選び、トリミングとプレビューを確認してから VRChat+ ギャラリーへアップロードします。
- **VRChat からスマートフォン**：ゲーム内で撮り、ギャラリーへ同期された写真を端末のアルバムへ保存します。
- **原画像の共有**：ギャラリーや Prints の画像を開き、複製を作らずに原画像をそのまま共有できます。
- **写真の管理**：ギャラリーの閲覧、拡大、ダウンロード、一括削除。VRChat+ 非加入者でも Prints は閲覧できます。

<div align="center">
  <img src="docs/介绍页/img/screens/android-gallery.webp" width="300" alt="Android の VRChat+ ギャラリー。写真カテゴリとアップロード操作"/>
</div>

### Android のリアルタイム通知

- よく使うグループごとにオンライン／オフライン通知を絞り込め、許可・禁止モードと個別の置き換え設定に対応します。
- Boop、フレンドリクエスト、グループイベント、VRChat の障害状況を受信します。
- 任意のバックグラウンド監視を有効にし、必要なら通知やバッテリー設定へ直接移動できます。
- アプリ内の受信トレイでまとめて確認・対応できます。

<div align="center">
  <img src="docs/介绍页/img/screens/android-home-dark.webp" width="300" alt="ダークテーマの VRCN ホーム画面"/>
</div>

### 待ち合わせ名札カード

- ホームで自分のアバターを長押しすると、対面での待ち合わせを想定した全画面カードが開きます。
- Info Bar、Spotlight、Side Tag のテンプレートから選択でき、縦横それぞれのレイアウトを用意しています。
- 背景にはプロフィールの背景画、端末の写真、VRChat ギャラリー画像を使い、ステータス、言語、グループ、プロフィールエフェクトまで表示できます。
- プロフィールとソーシャルリンクの QR コードを最大 4 つまで追加し、カードを端末のギャラリーへ保存できます。

<div align="center">
  <img src="docs/介绍页/img/screens/nameplate-infobar.webp" width="300" alt="Info Bar テンプレートの全画面待ち合わせ名札カード。写真、名前、言語旗、プロフィール QR コードを表示"/>
</div>

## その他の機能

- **プロフィールとコンテンツ**：ステータス、自己紹介、言語、代名詞、ソーシャルリンクの編集。作成したワールド、アバター、お気に入りのワールド閲覧。
- **ワールドとグループ**：ワールドとグループの検索。インスタンス、最近訪れたワールド、グループの投稿、メンバー、ギャラリー、グループインスタンスの確認。
- **アバター管理**：アバターの詳細表示、切り替えとコピー、アップロードしたアバターの名前・説明・表紙の編集。
- **アカウントと UI**：複数アカウント、メールと 2FA 認証、4 言語の UI、テーマ、共有トランジション、レスポンシブレイアウト。
- **レベルシステム**：アプリ内の進捗をレベルとバッジで記録し、続けるプレイヤーへフィードバックを返します。

## 対応プラットフォーム

| プラットフォーム | 状態 | 備考 |
| --- | --- | --- |
| Android | フル対応 | ネイティブ通知、バックグラウンドのフレンド監視、vrchat.com のリンク保護。Android 7.0（API 24）以降 |

デスクトップ版と iOS 版はまだ公開していません。コードは Kotlin Multiplatform を用いて記述されており、将来的な対象追加の可能性もあります。

## 技術スタック

- Kotlin Multiplatform 2.2.20 と Compose Multiplatform 1.10.3
- Ktor、kotlinx.serialization、Room、Coil
- Koin、Lifecycle ViewModel、Navigation 3、Material 3 Adaptive
- Android minSdk 24、targetSdk 36、compileSdk 36

## プライバシーと免責事項

- フレンドのアクティビティ、キャッシュ、待ち合わせカードの設定は端末内に留まります。[プライバシーポリシー](privacy-policy.md)をご覧ください。
- VRCN は VRChat Inc. とは関係がなく、その見解や意見を代表するものではありません。
- VRCN はゲームクライアントを変更しません。責任をもって使用し、[VRChat 利用規約](https://hello.vrchat.com/legal)および関連法規に従ってください。
- 本アプリの使用によって生じた損害について、作者は責任を負いません。

## ライセンスとクレジット

VRCN は [MIT ライセンス](LICENSE)のもとでオープンソースとして公開しています。

本プロジェクトは MIT ライセンスのオープンソースプロジェクト [VRCM](https://github.com/vrcm-team/VRCM)（原作者 KAMOsama）のフォークであり、Android 単一プラットフォーム向けの配布を念頭に置いて、機能の適応とリブランドを行いました。MIT 規約に従い、元の著作権表示は `LICENSE` に保持しています。このフォークへの変更は各リリースノートに記載しています。

不具合報告や機能の提案を歓迎します。このリポジトリに Issue を作成してください。

<div align="center">

[問題を報告](https://github.com/Allusiro/VRCN/issues) · [機能を提案](https://github.com/Allusiro/VRCN/discussions)

</div>
