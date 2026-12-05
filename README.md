# Adroid Keymapper

Mapeador de teclado/mouse físicos para controles por toque no **Android 14 e versões posteriores**.

O aplicativo é executado localmente no dispositivo, com interface desenvolvida em Flutter e mapeamento nativo em Kotlin/C++.

[Changelog](CHANGELOG.md)
[Releases](https://github.com/)

## Inicio

Atualmente, o aplicativo exibe seus controles em espanhol. Os nomes entre parênteses abaixo correspondem aos rótulos apresentados no app.

1. Na tela inicial, acesse as opções "Depuração sem fio" e "Exibir sobre outros aplicativos" para configurar as permissões do Android. Indicadores em verde (check) ou vermelho (x) mostram o status atual.
2. A "Depuração sem fio" também pode ser acessada em **Ajustes → Conexión**.
4. Se o mecanismo (engine) não estiver disponível, vá para **Ajustes → Conexión → Activar motor**. Realize o pareamento usando o código de depuração sem fio do Android e insira-o através da notificação.
5. Uma vez autorizado, a opção **Reactivar sin código** permite reutilizar o pareamento. Consulte o [guia de ativação](docs/ACTIVATE_ADB.md).
6. Adicione um jogo e toque nele para abri-lo. Use a opção **Mapear** para posicionar os controles e salvar um perfil.
7. O ícone flutuante permite selecionar perfis, realizar o mapeamento e alternar entre os modos de controle e cursor.
8. Enquanto uma sessão estiver ativa, a opção **Cerrar sesión** aparecerá no card correspondente na tela inicial. A sessão também é encerrada automaticamente quando a tarefa e a janela do jogo são finalizadas.
9. Minimizar ou mover o jogo apenas pausa a sessão, em vez de encerrá-la.

O mecanismo é executado no dispositivo sob uma identidade ADB autorizada. 
A captura de dispositivos de entrada externos é gerenciada automaticamente durante a sessão; não há uma chave seletora específica para a captura nativa. 
O aplicativo não requer acesso root nem serviços de acessibilidade. 
Ativação via USB exige um computador com o ADB instalado. 
A ativação sem fio local é uma alternativa. 
Após uma atualização do APK ou a reinicialização do mecanismo, encerre o processo anterior (backend) e reative o mecanismo. 

## Mapeamento e exibição

- Mapeie teclas WASD, movimento da câmera(Mouse AIM), ações de toque, botões M1/M2, macros de ponto, repetição e um cursor para mapas/inventários, totalizando até 24 ações e macros.
- Os perfis podem ser exportados e importados como arquivos `.uwumouse.json`.
- A função **Repetir** suporta intervalos de 30 a 5000 ms. A opção **Manter em loop** inicia e interrompe a repetição a cada pressionamento; seu temporizador opcional aceita valores de 0 a 86400 segundos (sendo 0 equivalente a sem temporizador). Pausar, fechar ou sair do modo de controle cancela o loop e libera os toques associados.
- O controle da câmera utiliza uma "zona de suavização" (smooth region) e preserva movimentos fracionários.
- O sistema de entrada física descarta amostras com mais de 100 ms para evitar a reprodução de movimentos obsoletos.
- Os limites de captura variam de 100 a 1000 Hz, ou podem ser definidos como ilimitados; isso não altera a taxa de polling (frequência de amostragem) do hardware do mouse. As métricas internas de tempo não medem a latência entre o mouse e a imagem exibida.
- No menu, em **Sistema → Resolução personalizada**, você encontrará uma chave seletora e campos para definir largura e altura. Ative a opção, insira as dimensões do monitor e clique no ícone de confirmação (check) para aplicar.
- O ícone de redefinição ou a desativação da chave restauram a configuração anterior. O mapeamento é interrompido antes da alteração da geometria; verifique a calibração antes de voltar a jogar.
- A alteração da resolução afeta a exibição lógica do jogo. No modo espelhado, isso também pode alterar a imagem exibida no próprio celular. As dimensões suportadas e os resultados obtidos dependem do dispositivo e do adaptador de vídeo.
- No modo DeX, a operação é aplicada à tela onde o jogo está sendo exibido; caso não seja suportada, ela não é redirecionada para a tela do celular.
- Perfis para o celular e para telas externas utilizam calibrações distintas. Alterar o tamanho, a posição ou a orientação de uma janela no modo DeX pode exigir uma nova calibração.

## Compatibilidade e validação

A versão mínima suportada é o Android 14 (API 34). 
O processo de integração contínua (CI) compila o aplicativo para as arquiteturas **arm64-v8a**, **armeabi-v7a** e **x86_64**, realizando verificações estáticas, de compilação e de empacotamento. 

## Documentação 

[Documentação](docs/README.md)
[Arquitetura do Projeto](docs/ARCHITECTURE.md)
[mapa de módulos](docs/MODULES.md)
[guia de compilação](docs/CI_ANDROID.md)
[análise de desempenho](PERFORMANCE_REVIEW.md) 

## Compilação e instalação

O GitHub Actions gera APKs de desenvolvimento e somas de verificação (checksums) SHA-256. 
As compilações geradas pelo fluxo de trabalho utilizam um certificado de depuração Android criado automaticamente; por isso, pode não ser possível instalar um novo APK sobre uma versão anterior (atualização direta).
 
