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
  <img src="docs/介绍页/img/screens/readme-01-home-location.webp" width="300" alt="ダークテーマの VRCN Android ホーム画面。「位置」ビューが選択され、フレンドがいるルームやインスタンスがカードで並ぶ"/>
  <img src="docs/介绍页/img/screens/readme-02-notifications.webp" width="300" alt="VRCN の Android 向け「通知とバックグラウンド」設定画面。フレンドのオンライン・オフライン通知、Boop 通知、フレンドリクエスト、グループ通知、VRChat サービス状態、バックグラウンド監視のスイッチが並ぶ"/>
</div>

VRCN は Android 向けの VRChat コンパニオンアプリです。気になる人や場所を手元に置き、誰がオンラインでどこにいるかを確認したり、フレンドがいるインスタンスへ自分を招待したりできます。VRChat ギャラリーの写真や待ち合わせ用の名刺も、スマートフォンで扱えます。

- **フレンドの居場所を確認** —— ホームはフレンドを場所ごとに整理するので、参加したいワールドやインスタンスを一覧から探せます。
- **活動を確認** —— 任意のバックグラウンド監視で、アプリが背後にある間もフレンドの状態、Boop、リクエスト、グループイベントを見守ります。システム通知の到達は、権限や端末のバッテリー設定にも左右されます。
- **アプリ内で操作** —— フレンドのインスタンスを確認して自分を招待し、Boop を送り、フレンドリクエストや招待に応じられます。
- **コンテンツを手元に** —— 対応する VRChat+ ギャラリーのカテゴリーへ写真をアップロードし、ゲーム内で撮って同期された写真を端末へ保存し、プレビューから元画像を共有できます。
- **対面の場でも映える** —— 全画面の待ち合わせカードに、アバター、ステータス、言語、プロフィール QR コードなどを設定できます。
- **アプリ内で更新を確認** —— アプリ内で更新を確認して Android 用 APK をダウンロードし、端末のシステムインストーラーで導入します。VRCN からのインストール許可を求められる場合があります。APK を自分で探す必要はありません。

[最新版をダウンロード](https://github.com/Allusiro/VRCN/releases/latest) · [すべてのリリース](https://github.com/Allusiro/VRCN/releases) · [プライバシーポリシー](privacy-policy.md)

</div>

## 主な機能

### ソーシャルグラフと共有の履歴

- **場所別のフレンド一覧**：仲間をいる場所ごとに一覧表示し、ワールドやインスタンスへそのまま移動できます。
- **フレンドの履歴**：プロフィールからオンライン／オフライン、ワールドの移動、ステータスや一言の変更を振り返れます。
- **一緒にいた時間**：最後に会った日、会った回数、観測した活動が重なっていた時間を確認できます。
- **共通のつながり**：プロフィール画面を離れずに、共通のフレンドやグループを見つけられます。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-03-network.webp" width="300" alt="ダークテーマの VRCN Android フレンド関係図。「コミュニティ」ビューが選択され、色分けされた凡例と色付きの領域の上に、線で結ばれた多数のアバターやプレースホルダーのノードが表示される"/>
</div>

> アクティビティと一緒にいた時間の記録は、VRCN が起動中に観測した範囲に限られます。Android で任意のバックグラウンド監視を有効にすると、アプリが背後にある間も観測は続きます。VRChat アカウント全体の履歴ではありません。

### モバイルのショートカットとゲーム内操作

- **クリップボード認識**：対応する公式 VRChat のユーザー、ワールド、グループ、アバターの URL をコピーし、VRCN に戻って確認すれば直接ジャンプします。
- **対応する公式 VRChat リンクを VRCN で開く**：Android 12 以降は、VRCN のアプリ情報 → **デフォルトで開く** → **リンクを追加** で `vrchat.com` と `www.vrchat.com` を追加してください。設定後は、これらのドメインの対応リンクをブラウザではなく VRCN で処理できます。
- **システム共有**：対応する公式 VRChat のユーザー、ワールド、グループ、アバターのリンクを Android の共有シートから送れます。
- **アプリ内で交流**：フレンドのインスタンス確認、自分への招待、Boop の送信、フレンドリクエストや招待への対応。

### スマートフォンの写真と VRChat ギャラリー：アップロード・保存・共有

- **スマートフォンから VRChat**：端末の画像を選び、対応する VRChat+ ギャラリーのカテゴリーへアップロードします。Print 画像は先にトリミングとプレビューの編集画面を経由します。アップロードには VRC+ が必要です。
- **VRChat からスマートフォン**：ゲーム内で撮り、ギャラリーへ同期された写真を端末のアルバムへ保存します。
- **元画像を共有**：Gallery または Prints の画像を開き、Android の共有シートから元画像を送れます。この操作で写真ライブラリに別のコピーは作られません。
- **アプリ内でギャラリーを管理**：閲覧や拡大プレビュー、端末への画像保存、Gallery の項目の一括削除に対応します。VRC+ でないユーザーも Prints は閲覧できます。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-04-gallery.webp" width="300" alt="ダークテーマの VRCN Android ギャラリー画面。Gallery、Print、Icon と右端に一部見える Emoji のタブがあり、Print が選択されて、角丸のサムネイルが 2 列で並ぶ"/>
</div>

### Android のシステム通知とバックグラウンド監視

通知は、監視が有効な間に VRCN が受け取ったイベントをもとに生成されます。システム通知の到達は、通知権限や端末のバッテリー設定にも左右されます。

- お気に入りグループのルールをオンライン／オフライン通知に適用し、選択した対象を除外するか、選択した対象だけ通知するかを選べます。フレンドごとの上書きも可能です。
- Boop、フレンドリクエスト、グループのお知らせ、イベント、管理メッセージ、VRChat のサービス障害と復旧について通知を設定できます。
- Android で任意のバックグラウンド監視を有効にでき、必要に応じて通知権限やバッテリー管理の設定へ移動できます。
- 独立した通知センターで通知を確認し、アプリ内で対応できます。
- ルールは以降の観測にのみ適用され、キャッシュ済みの履歴は再生しません。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-05-home-dark.webp" width="300" alt="ダークテーマの VRCN Android ホーム画面。「位置」ビューが選択され、フレンドがいるルームやインスタンスが縦に一覧表示される"/>
</div>

### 待ち合わせ名札カード

- ホームで自分のアバターを長押しすると、対面での待ち合わせを想定した全画面カードが開きます。
- Info Bar、Spotlight、Side Tag のテンプレートから選択でき、縦横それぞれのレイアウトを用意しています。
- 背景にはプロフィールの背景画、スマートフォンの写真、VRChat Gallery の画像を使い、ステータス、言語、メイングループなどを必要に応じて選べます。VRChat のアバターフレーム、プロフィールエフェクト、ネームプレートエフェクトも設定できます。
- VRChat プロフィールとプロフィール内のソーシャルリンクの QR コードを最大 4 つまで追加し、完成したカードを端末の写真ライブラリへ保存できます。

下のスクリーンショットはプロフィール画面で、待ち合わせ名札カードではありません。上で紹介したカード機能は、この画像とは別の機能です。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-06-profile.webp" width="300" alt="ダークテーマの VRCN Android プロフィール画面。キャラクターのカバー画像、アカウント名とバッジ、レベルとチェックインの進捗、下部に自己紹介カードが表示される"/>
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
| Android | フル対応 | Android のシステム通知、任意のバックグラウンド監視、対応する公式 VRChat リンクの処理。Android 7.0（API 24）以降 |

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
