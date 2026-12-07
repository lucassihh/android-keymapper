## Mouse side-button navigation fix

- O editor agora identifica BACK/FORWARD pela capacidade do dispositivo (`InputDevice.supportsSource(SOURCE_MOUSE)`) e também pelos dispositivos já observados em eventos de mouse.
- Durante a atribuição de ações/macros, `KEYCODE_BACK` e `KEYCODE_FORWARD` são convertidos para M4/M5, mesmo quando o Android os entrega como eventos de teclado.
- Os eventos laterais do mouse são consumidos no editor mesmo sem uma atribuição pendente, impedindo que BACK feche/cancele o editor ou acione a navegação do sistema.
- Adicionados testes unitários para a conversão dos aliases e para não converter teclas BACK/FORWARD de teclados comuns.


## Mouse extras

- Mantém M3 e encaminha M4/M5 pela trilha serializada principal para preservar as bordas físicas de Back/Forward.
- Adiciona Scroll Up/Scroll Down como gatilhos de ações e macros; passos de roda de alta resolução são acumulados e convertidos em pulsos curtos DOWN/UP.
- O editor captura a rolagem vertical ao atribuir um gatilho e identifica os novos gatilhos nos marcadores.
- Normaliza `KEY_BACK`/`KEY_FORWARD` reportados por algumas interfaces HID como M4/M5. A associação também cobre interfaces auxiliares de teclado do mesmo dispositivo físico, correlacionadas por `EVIOCGPHYS`/`EVIOCGUNIQ`, sem converter teclas de navegação de teclados independentes.

# Changlogs UwU Mouse

## 0.3.22+74 Edge Fix

Correção de Mapeamento nas bordas da tela
Evitar que as faixas laterais de gestos do Android/Samsung provoquem a interrupção de todo o mapeamento, preservando as proteções contra sobreposições reais e perda de foco.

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


## 0.3.14+53

- Adicionada a opção «Otimização Aprimorada FreeFire» às configurações de câmera do perfil, desativada por padrão. Aplica uma compensação horizontal de acordo com a posição e a densidade, com acumulação de valores fracionários e sem filtros temporais. O modo anterior e a Mira precisa mantêm seu comportamento.
- As barras de configuração do editor e da bolha agora incluem botões −/+ para avançar ou retroceder um passo, respeitando os limites e a confirmação das alterações.
- Mostrar o cursor não ativa mais a digitação pelo teclado físico. A opção «Teclado» é ativada manualmente pela bolha e desativada ao ocultar o cursor, encerrar a sessão ou mudar de contexto.
- A seleção manual do teclado é preservada ao retomar o mesmo cursor pelo menu, inclusive durante a substituição da captura. Uma perda real da captura ou uma entrada física mantida pressionada cancela essa seleção.

## 0.3.13+51

- Os nomes do controlador, da política, das funções auxiliares e dos diagnósticos da câmera foram padronizados sob o nome UwU Mouse, preservando os cálculos, a ordem dos eventos e o formato dos perfis salvos.

## 0.3.12+50

- Teclas e botões comuns dos jogos podem entrar diretamente na fila ordenada do mecanismo quando preservam a captura, a sessão e o proprietário do ponteiro. Menu, cursor, modificadores e ações complexas continuam mantendo suas barreiras de interface.
- Um movimento (MOVE) de câmera que já esteja pendente e a próxima transição de estado do contato compartilham uma chamada Binder com duração limitada. O Android continua recebendo dois eventos ordenados, cada um com sua confirmação e controle de recuperação. Os movimentos do joystick mantêm seus limites anteriores.
- A confirmação positiva de foco é compartilhada somente dentro dessa operação de dois eventos e permanece válida por 8 ms a partir do início da consulta. Ao pausar, o próximo envio que ainda não tiver começado é impedido, sem precisar aguardar o término da chamada ativa.
- O limite absoluto de 30 minutos é substituído por 30 minutos de inatividade desde a última entrada aceita. Os sinais de atividade (heartbeats) não renovam esse prazo, e uma confirmação atrasada não reativa uma sessão encerrada ou expirada.
- Adicionada uma carga isolada do InputLab e separadas as medições de operações compostas. Suas marcações sintéticas não representam a latência física do mouse.