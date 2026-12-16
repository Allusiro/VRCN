#define AppName "VRCN"
#define AppVersion "1.1.6"
#define SourceDir "..\composeApp\build\compose\binaries\main-release\app\VRCN"

[Setup]
AppId={{AEBFB803-0655-4C7E-8C79-F29E14618397}
AppName={#AppName}
AppVersion={#AppVersion}
AppPublisher=VRCN Team
AppPublisherURL=https://github.com/vrcn-team/VRCN
DefaultDirName={localappdata}\Programs\{#AppName}
DefaultGroupName={#AppName}
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir=..\composeApp\build\installer
OutputBaseFilename=VRCN-v{#AppVersion}-setup
SetupIconFile=..\composeApp\src\desktopMain\resources\VRCN.ico
UninstallDisplayIcon={app}\VRCN.exe
Compression=lzma2/ultra64
SolidCompression=yes
WizardStyle=modern

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"
Name: "chinesesimplified"; MessagesFile: "ChineseSimplified.isl"
Name: "chinesetraditional"; MessagesFile: "ChineseTraditional.isl"
Name: "japanese"; MessagesFile: "Japanese.isl"

[CustomMessages]
english.CreateDesktopShortcut=Create a desktop shortcut
chinesesimplified.CreateDesktopShortcut=创建桌面快捷方式
chinesetraditional.CreateDesktopShortcut=建立桌面捷徑
japanese.CreateDesktopShortcut=デスクトップショートカットを作成
english.AdditionalShortcuts=Additional shortcuts:
chinesesimplified.AdditionalShortcuts=附加快捷方式：
chinesetraditional.AdditionalShortcuts=其他捷徑：
japanese.AdditionalShortcuts=追加のショートカット：
english.LaunchVrcn=Launch VRCN
chinesesimplified.LaunchVrcn=启动 VRCN
chinesetraditional.LaunchVrcn=啟動 VRCN
japanese.LaunchVrcn=VRCN を起動

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopShortcut}"; GroupDescription: "{cm:AdditionalShortcuts}"

[InstallDelete]
Type: filesandordirs; Name: "{app}\app"
Type: filesandordirs; Name: "{app}\runtime"

[Files]
Source: "{#SourceDir}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\VRCN"; Filename: "{app}\VRCN.exe"
Name: "{autodesktop}\VRCN"; Filename: "{app}\VRCN.exe"; Tasks: desktopicon

[Run]
Filename: "{app}\VRCN.exe"; Description: "{cm:LaunchVrcn}"; Flags: nowait postinstall skipifsilent
