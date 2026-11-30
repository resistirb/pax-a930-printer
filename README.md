# ModerninhaPrint — PAX A930

Aplicativo Android de teste para impressão na impressora térmica integrada da PAX A930, utilizando a API Neptune.

> **Aviso:** use somente em uma PAX A930 de teste ou em um terminal que você tenha autorização explícita para administrar. Não use em produção nem imprima dados de cartão, senhas ou dados pessoais. A instalação de APKs e o acesso ao SDK podem estar sujeitos às regras do fabricante e do proprietário do terminal.

## Estrutura importante

- `app/src/`: código-fonte Android.
- `app/libs/NeptuneLiteApi.jar`: biblioteca Java da API Neptune.
- `app/src/main/jniLibs/`: bibliotecas nativas usadas pelo aplicativo.
- `gradle/wrapper/` e `gradlew.bat`: Gradle Wrapper para compilar o projeto.
- `Compilar_APK.bat`: script de compilação incluído no projeto.
- `Testar_Conexao_PAX.bat`: script de teste de conexão incluído no projeto.
- `instalar_no_terminal.bat`: script de instalação incluído no projeto.
- `paydroidtool/`: ferramentas PAX usadas localmente, incluindo `pax_adb.exe`.

## Requisitos

1. Windows.
2. Java/JDK compatível com a versão do Android Gradle Plugin configurada no projeto.
3. Uma PAX A930 de teste, cabo USB e drivers apropriados.
4. Ferramentas PAX/PayDroid obtidas de uma fonte autorizada.
5. Arquivos do SDK Neptune e bibliotecas nativas necessários ao projeto, respeitando a licença de distribuição da PAX.

**Importante sobre o SDK:** `NeptuneLiteApi.jar` e os arquivos `.so` podem ser componentes proprietários. Antes de publicar o repositório, confirme se a licença permite redistribuí-los. Se não permitir, não os envie ao GitHub; documente como obtê-los legalmente e coloque-os localmente nos caminhos esperados pelo projeto.

## Compilar o APK

Abra o PowerShell na pasta raiz do projeto — a pasta que contém `gradlew.bat` — e execute:

```powershell
.\gradlew.bat --version
.\gradlew.bat clean assembleDebug
```

Também existe o arquivo `Compilar_APK.bat`, que pode ser usado como alternativa:

```powershell
.\Compilar_APK.bat
```

Se a compilação terminar com sucesso, o APK de debug normalmente ficará em:

```text
app\build\outputs\apk\debug\app-debug.apk
```

A pasta `app\build\` é gerada automaticamente pelo Gradle. Se ela for apagada, será recriada na próxima compilação.

## Testar a conexão com a PAX A930

1. Ligue a maquininha e conecte-a ao computador por USB.
2. Use somente um terminal de teste/autorizado e habilite o modo de depuração conforme o procedimento autorizado do fabricante ou administrador.
3. Na pasta raiz do projeto, execute:

```powershell
.\Testar_Conexao_PAX.bat
```

O script deve indicar se a ferramenta consegue reconhecer o terminal. O projeto inclui a ferramenta PAX ADB em `paydroidtool\PayDroid Tool\bin\pax_adb.exe`.

## Instalar o APK no terminal

Depois de compilar e confirmar a conexão:

1. Execute o instalador incluído:

```powershell
.\instalar_no_terminal.bat
```

2. Siga as mensagens do script.
3. Ao terminar, confira se o aplicativo aparece no terminal e faça somente uma impressão de teste, sem dados reais ou sensíveis.

O procedimento de instalação pode variar conforme a versão do PayDroid, as permissões do terminal e a versão da ferramenta PAX. Não tente contornar bloqueios administrativos nem alterar propriedades de sistema para forçar a instalação. Se o terminal bloquear o processo, solicite a liberação ao administrador ou ao suporte autorizado da PAX/PagBank.

## Ferramentas e arquivos locais

- `puxar_sdk_da_maquininha.bat`: script auxiliar que existe neste projeto. Confira o conteúdo antes de executá-lo e use-o somente em um terminal autorizado.
- `paydroidtool/`: mantenha uma cópia local das ferramentas necessárias, mas não publique executáveis, drivers, firmware ou componentes proprietários sem autorização.
- `local.properties`: configuração local do Android/Gradle; não deve ser compartilhada porque pode conter caminhos específicos do computador.

## Limpeza de arquivos gerados

É seguro remover os caches e resultados de compilação abaixo; o Gradle os recria:

```text
.gradle/
app/build/
```

Não remova `app/src/`, `app/libs/`, `app/src/main/jniLibs/`, `gradle/wrapper/`, os arquivos Gradle da raiz ou os scripts `.bat` necessários ao fluxo de trabalho.

## Diagnóstico rápido

- **Falha ao compilar:** confira `java -version`, execute `.\gradlew.bat --version` e verifique se as bibliotecas Neptune exigidas estão nos caminhos indicados.
- **Terminal não reconhecido:** confira cabo/driver e execute `Testar_Conexao_PAX.bat`. A ferramenta PAX ADB pode se comportar de forma diferente do ADB Android comum.
- **Instalação bloqueada:** verifique permissões e compatibilidade com o administrador do terminal e o suporte autorizado. Não desative proteções nem altere configurações de segurança.
- **Impressão falha:** confirme que o serviço Neptune está disponível nessa versão do PayDroid e que o papel está corretamente instalado.

## Estado do projeto

Registre aqui as versões realmente testadas:

- Modelo: PAX A930
- Versão do PayDroid: preencher após conferir no terminal
- Versão do Neptune SDK: preencher após conferir o SDK
- Versão do Java/JDK: preencher após `java -version`
- Último teste de impressão: preencher com a data e o resultado
