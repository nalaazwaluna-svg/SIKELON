@echo off
rem Membangun dist\SIKELON.jar dari folder src. Jalankan dari folder utama proyek.
if exist build\classes rmdir /s /q build\classes
mkdir build\classes
if not exist dist mkdir dist
dir /s /b src\*.java > sumber.txt
javac -encoding UTF-8 -d build\classes @sumber.txt
del sumber.txt
jar cfm dist\SIKELON.jar manifest.txt -C build\classes .
echo Selesai: dist\SIKELON.jar
