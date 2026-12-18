from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app" / "src" / "main" / "java" / "jp" / "local" / "fax2840usb"

def read(name):
    return (JAVA / name).read_text(encoding="utf-8")

def main():
    diag = read("PrintDiagnostics.java")
    assert "KEY_HISTORY" in diag
    assert "MAX_HISTORY_ENTRIES = 8" in diag
    assert "static String history" in diag
    assert "archivePreviousSession" in diag

    usb = read("Fax2840Usb.java")
    assert "DiagnosticSink" in usb
    assert "setDiagnosticSink" in usb
    assert "USB retry=" in usb
    assert "offset=" in usb
    assert "port=" in usb

    service = read("Fax2840PrintService.java")
    assert "usb.setDiagnosticSink(diag::add)" in service

    main = read("MainActivity.java")
    assert "直近の印刷診断ログ" in main
    assert "診断ログをコピー" in main
    assert "PrintDiagnostics.history(this)" in main
    assert "ClipboardManager" in main

    print("v1.3.11 diagnostic history regression checks passed")

if __name__ == "__main__":
    main()
