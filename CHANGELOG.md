# Changlogs UwU Mouse

## 0.3.22+74 - Added Mouse Buttons support 

- O editor agora identifica BACK/FORWARD pela capacidade do dispositivo (`InputDevice.supportsSource(SOURCE_MOUSE)`) e também pelos dispositivos já observados em eventos de mouse.
- Durante a atribuição de ações/macros, `KEYCODE_BACK` e `KEYCODE_FORWARD` são convertidos para M4/M5, mesmo quando o Android os entrega como eventos de teclado.
- Os eventos laterais do mouse são consumidos no editor mesmo sem uma atribuição pendente, impedindo que BACK feche/cancele o editor ou acione a navegação do sistema.
- Adicionados testes unitários para a conversão dos aliases e para não converter teclas BACK/FORWARD de teclados comuns.
- Mouse Buttons:
  - M1 - Mouse left ( Fire )
  - M2 - Mouse right ( Aim )
  - M3 - Mouse Middle Button
  - SC ⬆️ - Scroll Up
  - SC ⬇️ - Scroll Down


## 0.3.22+74 - Keymapper Fix (Edge screen)

- Correção mapear ações nas bordas do display
- Evitar que as faixas laterais de gestos do Android provoquem a interrupção do mapeamento
- Mantem preservado as proteções contra sobreposições reais e perda de foco.

Modificações

### 1. SessionPolicy.kt 
**Arquivo** `mapper-core/src/main/kotlin/dev/uwumouse/app/session/SessionPolicy.kt`

- Adicionada a função `isPeripheralSystemEdgeWindow()`.
- Adicionada a função `blocksTouchPoints()`.
- Criada uma exceção para determinadas janelas laterais do `com.android.systemui`.
- A exceção exige que a janela:
  - Seja do tipo `3` (`TYPE_SYSTEM`).
  - Pertença ao pacote `com.android.systemui`.
  - Esteja na mesma tela que o jogo.
  - Esteja em uma camada superior à janela do jogo.
  - Esteja junto a uma das laterais da tela.
  - Tenha largura de até 8% da largura do jogo.
  - Tenha altura de pelo menos 75% da altura do jogo.
  - Alcance as regiões superior e inferior dentro da tolerância definida.
- Mantida a identificação de janelas potencialmente bloqueadoras. A exceção afeta somente a rejeição individual de pontos de toque.

### 2. NativeSessionHost.kt
**Arquivo:** `app/src/main/kotlin/dev/uwumouse/app/runtime/NativeSessionHost.kt`

- Alterada a construção de `blockedWindows`.
- Antes, todas as janelas externas consideradas potencialmente bloqueadoras entravam na lista de regiões proibidas.
- Agora, a lista utiliza `SessionPolicy.blocksTouchPoints()`.
- As faixas laterais reconhecidas como regiões de gesto do sistema deixam de rejeitar pontos de toque do jogo.

### 3. SessionPolicyTest.kt
**Arquivo de teste:** `mapper-core/src/test/kotlin/dev/uwumouse/app/session/SessionPolicyTest.kt`