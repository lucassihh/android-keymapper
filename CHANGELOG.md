# UwU Mouse changelog

The complete historical notes

## Correção de sobreposição do Android no modo Cursor livre
- O modo Cursor livre mantém a sessão e a captura ativas quando uma janela do sistema, como a barra de notificações, recebe o foco ou cobre o jogo.
- A autorização do modo Cursor continua exigindo que a janela real do jogo exista no display selecionado e que o display esteja ligado e desbloqueado.
- O modo Aim/câmera mantém a validação estrita de foco e sobreposição.
- O cursor livre passa a percorrer o display inteiro, sem ser limitado pelos bounds da janela ou pelas regiões cobertas por outras janelas.
- A injeção no modo Cursor livre também ignora os bounds de sobreposição, mas continua limitada à resolução física do display e exige uma janela de destino válida.
- Adicionados testes para a política de contexto do Cursor livre e para pontos de interação sob janelas sobrepostas.
- Validação arquitetural aprovada; testes Gradle pendentes porque a distribuição Gradle não pôde ser baixada no ambiente sem rede.

## 0.3.8+46 — 2026-11-10

- Configure custom resolution directly in the System panel: the switch unlocks the width and height fields, and the check and reset icons sit on the same row. Turning the switch off or resetting restores the previous display setting.
- Keep the System panel available while editing or after applying a display change, without authorizing game input or retaining exclusive capture while the session is stopped.
- Separate the wireless debugging and overlay permission cards in landscape.
- Add icons to System, appearance, editor, profile and activation controls; correct the close, refresh and settings glyphs. Center icons with their labels in editor and profile buttons.
- Remove the separate resolution activity and release physical input capture while editing resolution fields.

## Correção de cliques nas extremidades do display
- Separada a área real do display dos limites reportados para a janela do jogo.
- Cliques e novos contatos podem usar as bordas do display quando a janela de destino está confirmada.
- Mantido o bloqueio de pontos cobertos por janelas externas e a exigência de uma janela de destino válida.
- Adicionados diagnósticos de `displayBounds` e testes para bordas esquerda/direita, limites físicos e overlays.

## [Unreleased] — Cursor task-based admission

### Changed
- O modo Cursor livre deixa de depender do jogo estar em primeiro plano ou de sua janela continuar visível na lista de janelas do Android.
- A autorização do Cursor passa a depender de uma consulta válida que confirme a existência da tarefa do jogo, além de manter o display ligado e desbloqueado.
- Quando o Android omitir temporariamente a janela do jogo (por exemplo, ao abrir a barra de notificações), o Cursor livre utiliza a resolução completa do display como viewport.
- O modo Aim mantém a validação original de foco, janela visível e sobreposição.

### Tests
- Atualizados os testes de política para exigir identidade de pacote e presença confirmada da tarefa no modo Cursor.
- Incluídos casos negativos para consulta inválida, pacote divergente, tarefa encerrada, display desligado e dispositivo bloqueado.

### Validation
- `tools/check_architecture.py`: aprovado.
- Testes Gradle: não executados; o wrapper tentou baixar Gradle 9.5.0, mas o ambiente estava sem acesso DNS à distribuição.
