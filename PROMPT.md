# Melhorias projeto Android Flutter/Kotlin

# Sobre

Mapeador de teclado/mouse físicos para controles por toque no **Android 14 e versões posteriores**.
O aplicativo é executado localmente no dispositivo, com interface desenvolvida em Flutter e mapeamento nativo em Kotlin/C++.

## Leia antes 

Leia o arquivo `ARCHITECTURE.md` ele contém informações sobre a arquitetura do projeto.
O arquivo `android.zip` contém a pasta `android` com os principais arquivos do projeto.

Leia toda a lógica e vamos fazer a seguinte correção, a função suspender camera não deve parar outros comandos,
Por exemplo se eu tiver usando o wasd e suspender a câmera, o wasd não deve ser interrompido, atualmente a função de suspensão de camera para outras teclas.