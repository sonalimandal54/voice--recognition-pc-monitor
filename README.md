# Voice Recognition PC Monitor

A Java app for Windows to control and monitor your PC with your voice or by typing. Speech recognition runs offline using Vosk.

## Features
- Offline voice commands (say "computer" first, then the command)
- Screenshot, lock PC, open apps (Notepad, Calculator, Chrome, Edge, Paint)
- Volume up, volume down, mute
- Shutdown and restart with confirmation and cancel
- CPU, RAM, battery and disk status
- Background alerts for high CPU, high RAM and low battery
- Talks back using Windows text-to-speech
- Saves every command in activity.log

## Voice commands
computer time, computer date, computer status, computer cpu, computer ram, computer battery, computer disk, computer screenshot, computer lock, computer open notepad, computer open calculator, computer open chrome, computer volume up, computer volume down, computer mute, computer shutdown, computer cancel, computer history, computer exit

You can also type the same commands (without "computer") in the console.

## Tech stack
- Java 17, Maven
- Vosk (offline speech recognition)
- Java Sound API, Java AWT Robot
- Windows PowerShell
- Multithreading (voice, alerts, speaker)

## How to run
1. Clone this repository.
2. Download the model vosk-model-small-en-us-0.15 from https://alphacephei.com/vosk/models
3. Extract it and put its contents (am, conf, graph, ivector) inside a folder named model in the project root.
4. Open the project in IntelliJ IDEA, let Maven load, and run Main.
5. Say "computer time" or type help.

## Known limitations
- Windows only.
- The offline English model can mishear words, so speak clearly and pause between commands.
- Hindi/Hinglish commands are not supported yet.

## Roadmap
- Desktop window with live CPU/RAM meters
- System tray icon
- Settings file
- Hinglish commands
- exe installer

## Author
Made by Sonal as a learning project.
