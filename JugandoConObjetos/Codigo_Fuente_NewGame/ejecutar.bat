@echo off
title ObjectFight Mejorado - Iniciando...
echo Compilando ObjectFight Mejorado...

set JAVAC="C:\Program Files\Java\jdk-25\bin\javac.exe"
set JAVA="C:\Program Files\Java\jdk-25\bin\java.exe"
set SRC=src\main\java
set OUT=target\classes

if not exist %OUT% mkdir %OUT%

for /R %SRC% %%f in (*.java) do (
    %JAVAC% -encoding UTF-8 -d %OUT% "%%f" 2>nul
)

echo Iniciando juego...
%JAVA% -cp %OUT% com.objectfight.Main
