<div align="center">

# 🖨️ PAX A930 — Thermal Printer

**Integração Android com a impressora térmica interna dos terminais PAX A930.**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Language-Java-orange?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle&logoColor=white)
![Device](https://img.shields.io/badge/Device-PAX%20A930-2563EB)

</div>

---

## 📌 Sobre o projeto

Este projeto consiste em um aplicativo Android desenvolvido para explorar a comunicação com a impressora térmica integrada aos terminais de pagamento **PAX A930**.

A integração utiliza o **Neptune SDK**, disponibilizado pela PAX, permitindo o desenvolvimento de funcionalidades relacionadas à impressão diretamente no equipamento.

O projeto foi estruturado em Java, com separação entre a atividade principal, a integração com a impressora e o processamento de imagens.

## ⚙️ Tecnologias

| Tecnologia | Aplicação |
|---|---|
| Java | Desenvolvimento da aplicação |
| Android SDK | Plataforma de execução |
| Gradle | Sistema de compilação |
| PAX Neptune SDK | Comunicação com os recursos do terminal |
| JNI Libraries | Bibliotecas nativas necessárias à integração |

## 📂 Estrutura do projeto

```text
PAX-A930/
│
├── app/
│   ├── libs/
│   │   └── NeptuneLiteApi.jar
│   │
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/moderninha/photoprint/
│           │       ├── MainActivity.java
│           │       ├── printer/
│           │       │   └── PaxPrinter.java
│           │       └── util/
│           │           └── ImageProcessor.java
│           │
│           ├── jniLibs/
│           │   ├── armeabi/
│           │   └── armeabi-v7a/
│           │
│           ├── res/
│           │   ├── layout/
│           │   └── values/
│           │
│           └── AndroidManifest.xml
│
├── gradle/
│   └── wrapper/
│
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew.bat
├── .gitignore
└── README.md
```

### Organização do código

- **MainActivity.java:** atividade principal da aplicação.
- **PaxPrinter.java:** componente dedicado à integração com a impressora PAX.
- **ImageProcessor.java:** componente dedicado ao processamento de imagens.
- **NeptuneLiteApi.jar:** biblioteca de integração fornecida pela PAX.
- **jniLibs:** bibliotecas nativas utilizadas pelo projeto.

## 🛠️ Compilação

### Requisitos

- Windows 10 ou superior.
- JDK compatível com a versão do Gradle utilizada pelo projeto.
- Android SDK configurado.
- Dependências do Neptune SDK presentes no projeto.

### Gerar APK

Abra um terminal PowerShell na pasta raiz do projeto e execute:

```powershell
.\gradlew.bat --version
```

Em seguida, compile a aplicação:

```powershell
.\gradlew.bat clean assembleDebug
```

Após a conclusão, o APK será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

O comando `assembleDebug` gera uma versão de depuração, destinada a testes e desenvolvimento.

## 📱 Dispositivo

**PAX A930**

O aplicativo foi desenvolvido considerando a arquitetura de integração dos terminais PAX e a utilização de sua impressora térmica interna.

A instalação e os testes devem ser realizados em equipamentos autorizados, utilizando procedimentos oficiais ou aprovados pelo responsável pelo terminal.

As ferramentas proprietárias de manutenção e gerenciamento da PAX não fazem parte deste repositório.

## 🔒 Dependências e propriedade intelectual

Este projeto utiliza componentes de terceiros, incluindo bibliotecas do ecossistema PAX.

Os arquivos `NeptuneLiteApi.jar` e as bibliotecas nativas presentes em `jniLibs` permanecem sujeitos aos termos de licença de seus respectivos titulares.

A inclusão dessas dependências no ambiente de desenvolvimento não representa autorização para redistribuição.

Antes de disponibilizar publicamente o repositório, é necessário verificar as condições de distribuição estabelecidas pela PAX.

## 🗺️ Objetivo

O objetivo é desenvolver e documentar uma integração Android com o hardware de impressão térmica dos terminais PAX, mantendo uma estrutura de código organizada e de fácil manutenção.

---

<div align="center">

**Desenvolvido com Java, Android e PAX Neptune SDK.**

*PAX A930 Thermal Printer Integration*

</div>
