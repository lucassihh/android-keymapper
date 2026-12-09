# Melhorias projeto Android Flutter/Kotlin

# Sobre

Mapeador de teclado/mouse físicos para controles por toque no **Android 14 e versões posteriores**.
O aplicativo é executado localmente no dispositivo, com interface desenvolvida em Flutter e mapeamento nativo em Kotlin/C++.

## Leia antes 

O arquivo `android-keymapper.zip` contém todos os arquivos do projeto.
Leia o arquivo `docs/ARCHITECTURE.md` ele contém informações sobre a arquitetura do projeto.

A correção para a ação de suspender a câmera não interferir em outras ações funcionou bem, 
agora ela não para o wasd por exemplo, porém na função câmera tem 2 maneiras de suspender, tem a tecla para a câmera padrão logo quando adiciona a ação, e após abrir o sub-menu da câmera tem a função suspender

O que difere das duas são:

A função suspender abre e fecha o cursor automaticamente 
a função camera normal solta o cursor e fecha caso o usuário clicar novamente na tecla escolhida

Eu quero que a função de camera normal, tenha o mesmo comportamento da função suspender (não interfefir em outras ações)