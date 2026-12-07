# Melhorias projeto Android Flutter/Kotlin

# Sobre

Mapeador de teclado/mouse físicos para controles por toque no **Android 14 e versões posteriores**.
O aplicativo é executado localmente no dispositivo, com interface desenvolvida em Flutter e mapeamento nativo em Kotlin/C++.

## Objetivo

Leia a arquitetura do projeto [Arquitetura](docs/ARCHITECTURE.md) para entender o funcionamento.

E vamos fazer a seguinte modificação relacionado a liberação e função de camera mouse aim
A função de camera já funciona bem tem sensibilidade ajustável x e y, pode mudar a tecla de acionamento etc...

O problema é que quando faz o acionamento e a liberação ele para movimentos que eu tava fazendo antes, por exemplo se eu tiver usando o wasd e suspender o mouse o wasd para, o que me prejudica um pouco a jogabilidade

