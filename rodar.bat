@echo off
chcp 65001
echo.
echo Limpando arquivos anteriores...
rmdir /s /q out
del animais.db 2>nul
mkdir out
echo.
echo Compilando...
javac -encoding UTF-8 -cp lib\sqlite-jdbc.jar -d out src\model\Animal.java src\file\AnimalCSVReader.java src\dao\AnimalDAO.java src\main\Main.java
echo.
echo Executando...
echo.
java -cp out;lib\sqlite-jdbc.jar;lib\slf4j-api.jar;lib\slf4j-simple.jar main.Main