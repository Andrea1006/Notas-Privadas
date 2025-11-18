@echo off
echo ========================================
echo   Probando API Notas Privadas Seguras
echo ========================================
echo.

set BASE_URL=http://localhost:8080
set EMAIL=test@example.com
set PASSWORD=TestPassword123

echo [1/4] Registrando usuario...
curl -X POST %BASE_URL%/api/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"%EMAIL%\",\"password\":\"%PASSWORD%\"}"
echo.
echo.

echo [2/4] Haciendo login...
curl -X POST %BASE_URL%/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"%EMAIL%\",\"password\":\"%PASSWORD%\"}" ^
  -o token.json
echo.
echo.

echo Token guardado en token.json
echo.
echo IMPORTANTE: Copia el accessToken del archivo token.json
echo y usalo en los siguientes comandos reemplazando TU_TOKEN
echo.

echo [3/4] Para crear una nota, ejecuta:
echo curl -X POST %BASE_URL%/api/notes ^
echo   -H "Content-Type: application/json" ^
echo   -H "Authorization: Bearer TU_TOKEN" ^
echo   -d "{\"title\":\"Mi nota\",\"content\":\"Contenido\"}"
echo.

echo [4/4] Para listar notas, ejecuta:
echo curl -X GET %BASE_URL%/api/notes ^
echo   -H "Authorization: Bearer TU_TOKEN"
echo.

pause
