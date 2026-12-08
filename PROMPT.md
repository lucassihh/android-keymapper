# Melhorias projeto Android Flutter/Kotlin

# Sobre

Mapeador de teclado/mouse físicos para controles por toque no **Android 14 e versões posteriores**.
O aplicativo é executado localmente no dispositivo, com interface desenvolvida em Flutter e mapeamento nativo em Kotlin/C++.

## Objetivo

Leia a arquitetura do projeto [Arquitetura](docs/ARCHITECTURE.md) para entender o funcionamento.

E vamos fazer a seguinte modificação relacionado a liberação e função de camera mouse aim
A função de camera já funciona bem o problema é que quando faz o acionamento e a liberação ele para movimentos que eu tava fazendo antes, por exemplo se eu tiver usando o wasd e suspender o mouse o wasd para, o que me prejudica a jogabilidade.


Foi feita as seguintes modificações para tentar resolver o problema porem sem sucesso:

Alterações realizadas

| Arquivo  | Modificação |
| -------- | ----------- |
| MappingEngine.kt | Novos métodos de entrada e saída do cursor preservando contatos |
| SessionController.kt | Novo evento de transição temporária, separado da troca permanente |
| GameCursorTest.kt | Testes para WASD, ações simultâneas e liberação de botões |
| docs/ARCHITECTURE.md | Documentação atualizada

Agora faça uma análise priorizando esses arquivos no projeto:
Arquivos prioritários

- SessionController.kt
- MappingEngine.kt
- TouchComposer.kt
- NativeSessionHost.kt
- PointerTransitionGate.kt (Se existir)