# Arquitetura do UwU Mouse

## 1. Responsabilidade do aplicativo

UwU Mouse transforma eventos de um teclado e mouse físicos em ações de toque em jogos Android. O requisito mínimo documentado é Android 14 (API 34). A interface e o plano de controle são Flutter; o motor de entrada é nativo.

O aplicativo não usa root nem AccessibilityService. Para acessar dispositivos físicos e injetar toques, inicia um backend sob a identidade shell do Android (UID 2000), após autorização ADB feita pelo usuário.

## 2. Separação entre plano de controle e plano de entrada

### Plano de controle — Flutter

O código em `lib/` é responsável por:
- biblioteca de jogos e navegação;
- criação, edição, importação e exportação de perfis;
- permissões e fluxo de ativação;
- estado da sessão e configurações;
- comunicação com o adaptador Android por `MapperGateway`.

O canal `dev.uwumouse/control.v1` transporta comandos de controle e respostas. Não é o caminho de alta frequência dos eventos do mouse/teclado nem da injeção de toques.

### Plano de entrada — Android nativo

O caminho simplificado de um evento é:

```text
Teclado / mouse USB ou Bluetooth
            |
            v
 captura evdev (C++ / capture-native)
            |
            v
 contrato de captura (capture-api)
            |
            v
 backend-host / autorização da sessão
            |
            v
 mapper-core (perfil, macros, câmera, ações)
            |
            v
 injection-runtime (worker isolado)
            |
            v
 Android Input / eventos de toque
```

O contexto de janelas é consultado pelo `window-context` para confirmar o aplicativo/display de destino. A apresentação visual é independente desse caminho.

## 3. Módulos Android

| Módulo | Papel |
|---|---|
| `app` | Aplicativo Flutter/Android, permissões, composição e integração com o backend |
| `mapper-core` | Modelos, validação de perfil, mapeamento, macros, repetição e políticas de sessão |
| `capture-api` | Interfaces Kotlin para captura de entrada |
| `capture-native` | Leitura nativa evdev de teclado e mouse externos |
| `injection-api` | Contrato público entre app/backend e o mecanismo de injeção |
| `injection-runtime` | Worker isolado e transporte para injeção de toques |
| `backend-host` | Ponto de composição do backend shell, autorização, captura e recuperação |
| `window-context` | Leitura limitada e cache de metadados de janelas e displays |
| `presentation` | Editor, bolha flutuante, controles mapeados e cursor |
| `activation-transport` | Transporte e protocolo usados no emparelhamento/ativação ADB |
| `inputlab` | Aplicativo independente usado como receptor de diagnóstico; não é necessário para jogar |

Os diretórios `android/latencyprobe` e `android/platform-build` são ferramentas/ambientes auxiliares, não componentes obrigatórios do APK distribuído.

## 4. Perfis e sessão

Os perfis são persistidos localmente pela aplicação. O formato documentado usa schema 9 e pode ser exportado/importado como `.uwumouse.json`. O editor trabalha com um rascunho: salvar valida e aplica as alterações; cancelar mantém o perfil anterior.

A sessão é vinculada ao jogo e ao destino de exibição. Ao pausar, fechar ou sair do modo de controle, o sistema deve cancelar repetições e liberar os contatos mantidos. A sessão só é considerada encerrada automaticamente quando o desaparecimento da tarefa e da janela do jogo é confirmado; minimizar ou perder foco pausa a sessão em vez de encerrá-la.

## 5. Captura e injeção

`capture-native` lê eventos evdev de dispositivos externos reconhecidos. O módulo não interpreta perfis nem injeta toques. O broker e o backend coordenam a propriedade da captura e a validade da sessão.

`mapper-core` converte os eventos em ações lógicas, sem depender de Android, Flutter, Binder ou dispositivos físicos. O runtime de injeção é isolado do código de captura; o `backend-host` coordena os dois.

Essa separação é intencional: uma alteração no leitor físico não deve exigir mudanças na interface Flutter, e uma alteração visual não deve afetar o caminho de entrada.

## 6. Ativação

O backend precisa de uma identidade shell autorizada. Há dois caminhos documentados:
- ativação local no telefone usando Depuração sem fio e código de emparelhamento;
- ativação por um computador Windows com ADB por USB ou Wi-Fi.

A conexão ADB inicia o backend; o computador não precisa permanecer conectado depois da ativação. Um hub USB sozinho não executa ADB. Após atualizar o APK ou reiniciar/perder o backend, feche a sessão antiga e ative novamente.

## 7. Limites e validação

Compilar o APK confirma que o código e o empacotamento passaram pelas etapas executadas, mas não certifica todos os fabricantes, jogos, adaptadores ou periféricos. Alterações em captura, injeção, coordenadas, resolução, janelas ou ciclo de vida exigem testes físicos nos dispositivos-alvo.

A automação de testes está temporariamente desativada. As verificações estáticas, de arquitetura, toolchain, empacotamento, assinatura, bibliotecas nativas e ABI Android continuam no fluxo principal. Consulte [Build](CI_ANDROID.md) e [Testes desativados](TESTS_DISABLED.md).
