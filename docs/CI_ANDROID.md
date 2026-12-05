# Build Android e GitHub Actions

## O que o pipeline faz

O workflow principal é [Android APKs](../.github/workflows/android-apks.yml). Ele é executado em push para `main`, pull request para `main` e manualmente. O objetivo atual é compilar e publicar APKs de desenvolvimento, não executar a suíte de testes.

Etapas principais:

1. valida as versões fixadas em `android/toolchain.properties` e a versão Flutter;
2. instala Java, Flutter e componentes do Android SDK/NDK;
3. executa verificações estáticas de arquitetura e `flutter analyze`;
4. resolve dependências Flutter usando o lockfile;
5. compila APKs Release separados para `armeabi-v7a`, `arm64-v8a` e `x86_64`;
6. verifica alinhamento das bibliotecas nativas para páginas de memória de 16 KB;
7. executa tarefas Gradle de lint/compilação listadas em `tools/android-check-tasks.txt`;
8. verifica o uso da ABI JSON Android no bytecode compilado;
9. verifica application ID, versão, assinatura, ABI e bibliotecas obrigatórias;
10. publica APKs e checksums como artifacts do workflow.

## Assinatura

O build de CI usa o keystore debug gerado automaticamente pelo runner. Não precisa de `ANDROID_DEBUG_KEYSTORE_BASE64` nem de uma impressão digital fixa. Os APKs continuam assinados e verificáveis.

Como o runner é efêmero, cada execução pode usar uma chave diferente. Portanto, APKs de execuções distintas podem não atualizar a instalação anterior diretamente. Para atualizar por cima, use APKs assinados com o mesmo certificado. Caso contrário, exporte os perfis, desinstale a versão anterior e instale o APK novo; depois importe os perfis e conceda novamente as permissões necessárias.

Esta é uma assinatura de desenvolvimento. Não use a chave debug efêmera como estratégia de distribuição pública permanente.

## Build local no Windows

Pré-requisitos: Git, Flutter na versão fixada, JDK compatível, Android SDK/NDK e Python 3. O script tenta localizar Android Studio/JDK e Flutter no PATH, mas permite configurar os caminhos pelo ambiente.

```powershell
# APK debug
.\scripts\Build.ps1

# APK release de desenvolvimento
.\scripts\Build.ps1 -Release
```

O script executa verificações de toolchain, arquitetura, dependências, análise estática, build Flutter, alinhamento nativo, tarefas Android de lint/compilação e verificação da ABI JSON. Ele não executa testes automatizados enquanto a desativação temporária estiver em vigor.

Build manual simplificado:

```sh
flutter pub get --enforce-lockfile
flutter build apk --release --split-per-abi --android-project-arg=force-version-code-ignoring-abi=true
```

## Onde baixar

Após uma execução bem-sucedida, abra o workflow **Android APKs** no GitHub Actions e baixe os artifacts correspondentes à arquitetura do dispositivo. O workflow gera:
- `arm64-v8a` — maioria dos dispositivos Android atuais;
- `armeabi-v7a` — dispositivos ARM de 32 bits;
- `x86_64` — emuladores/dispositivos x86 de 64 bits;
- arquivo `SHA256SUMS.txt` com os hashes dos APKs.

## Compatibilidade

A versão mínima declarada é Android 14 (API 34). O build para uma ABI não garante que todos os dispositivos dessa ABI funcionem. Resolução, DeX, adaptadores HDMI, captura de periféricos e comportamento de jogos precisam de validação física.

O workflow de compatibilidade por emulador/instrumentation está desativado. A receita original foi preservada em `android-compatibility.yml.disabled` para referência; o GitHub Actions não executa arquivos com essa extensão.
