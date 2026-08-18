Set objShell = CreateObject("Shell.Application")
objShell.ShellExecute "powershell.exe", "-NoProfile -ExecutionPolicy Bypass -Command ""Add-Content -Path 'C:\Windows\System32\drivers\etc\hosts' -Value '`n127.0.0.1 railwaycomplaint'""", "", "runas", 1
