<div align="center">

<img src="docs/images/icon-256.png" width="80">

# Tearaway para o AYN Thor

**Nativo no AYN Thor, com as duas telas. Sem emulador.**

[English](README.md) · **Português**

<img src="docs/images/hero.jpg" alt="O jogo no Thor: a Iota no caminho de papel em cima, o painel traseiro na tela de baixo, aceso onde o dedo toca" width="60%">

</div>

## Índice

- [Baixar](#baixar)
- [O que é melhor que num emulador](#o-que-é-melhor-que-num-emulador)
- [Modelos do AYN Thor](#modelos-do-ayn-thor)
- [Como instalar](#como-instalar)
- [Controles](#controles)
- [Créditos e licença](#créditos-e-licença)

## Baixar

| Onde | Conversor | O que ele faz |
|:--|:--|:--|
| **Mac** (chip Apple) | [Tearaway-Converter.zip](https://github.com/aynthor-recomps/tearaway-vita/releases/latest/download/Tearaway-Converter.zip) | O `.apk` para o Thor |

Você precisa da sua própria cópia do jogo, **versão europeia** (PCSF00476). O conversor faz o jogo a partir dela, no seu computador. **Nenhum arquivo do jogo vem junto**, e não há `.apk` pronto: ele teria o código do jogo.

## O que é melhor que num emulador

- 🎮 **Código nativo**: o jogo do Vita traduzido para ARM ([Nativ](https://github.com/TheLostPantheon/nativ)). 30 fps, a taxa do próprio jogo, ou 60 fps com quadros intermediários (**60 fps** nas configurações).
- 🖥️ **O dobro da resolução do Vita** na tela de cima, ocupando ela inteira.
- 📱 **O painel traseiro é a tela de baixo**: toque nela para entrar no mundo da Iota por trás, e uma luz suave segue os seus dedos. Ou segure **L2** e toque na tela de cima.
- ⏳ **Sem congelamentos longos**: os efeitos são preparados enquanto o jogo carrega e ficam guardados, então cada lugar faz isso uma vez. Se algo precisar esperar, aparece um cenário de papel animado em vez de uma imagem parada.
- ✋ **Sacuda e incline**: um botão **Shake!** (Sacudir) onde o jogo pede para sacudir, o giroscópio do próprio Thor e **a sua foto** como o rosto no sol.
- 🌍 **13 idiomas, textos e vozes**, trocados nas configurações, que mudam junto: inglês, francês, alemão, italiano, espanhol, português, holandês, russo, polonês, sueco, dinamarquês, norueguês e finlandês.
- ⏩ **Direto ao ponto**: os cartões de logotipo do início são pulados (um só carregamento), e **Pular as falas** pula os narradores e as cenas.
- 🎨 **Temas** para a tela de baixo: Automático (pega as cores do jogo lá em cima), Black Piano ou Branco.
- ⚙️ **Configurações** na tela de baixo, em abas: idioma, volume, tema, vibração, movimento, resolução, nitidez, 60 fps, FPS, os pulos, a sua foto, e uma aba de **Ajuda** com os controles.
- 📮 **Direto para o jogo**: sem login e sem online.

<img src="docs/images/themes.jpg" alt="As configurações da tela de baixo nos três temas: Automático, Black Piano e Branco" width="90%">

## Modelos do AYN Thor

| Modelo | Chip | RAM | Situação |
|:--|:--|:--|:--|
| **Thor Max** / **Pro** / **Thor** | Snapdragon 8 Gen 2 | 16 / 12 / 8 GB | 🟢 Testado num Thor Pro: 30 fps em 2× |
| **Thor Lite** | Snapdragon 865 | 8 GB | 🟡 Ainda não testado. Se ficar lento, diminua a **Resolução** nas configurações |

Testado na abertura e na primeira fase até agora. A primeira visita a um lugar pode ter pausas curtas. O Thor não tem câmera: onde o jogo pede uma, aparece a sua foto ou uma cena de papel. As partes com microfone não foram testadas.

## Como instalar

**1. Ponha seus arquivos numa pasta só:**

| Arquivo | O que é |
|:--|:--|
| O jogo, `.pkg` | Sua própria cópia, versão europeia |
| `work.bin` ou `.rif` | A licença da sua cópia, do seu próprio Vita |
| `PSVUPDAT.PUP` | O sistema do Vita, do site do PlayStation (3.74) |

**2. Prepare o Mac** (uma vez), com o [Homebrew](https://brew.sh). A segunda linha pede para você aceitar a licença do Google:

```sh
brew install python@3.12 openjdk@21 && brew install --cask android-commandlinetools
```

```sh
sdkmanager "ndk;27.2.12479018" "build-tools;35.0.0" "platforms;android-35"
```

**3. Converta:** descompacte, abra a pasta **converter**, dê dois cliques em **Tearaway Converter** e escolha a sua pasta. Leva de 15 a 40 minutos e 20 GB livres.

**4. No Thor:** instale o `Tearaway.apk`, copie a pasta `PCSF00476` para **Download**, abra o jogo e escolha essa pasta. Depois de copiada, pode apagá-la do Download.

<details>
<summary>Meu Mac bloqueia o conversor</summary>

Ele não tem certificado pago: Ajustes do Sistema → Privacidade e Segurança → **Abrir Mesmo Assim**.

</details>

> [!WARNING]
> O jogo convertido tem código da sua cópia: não o compartilhe.

## Controles

| Thor | No jogo |
|:--|:--|
| Botões, analógicos, direcional | Como no Vita (o botão de baixo é o ✕) |
| L1 / R1 | L / R |
| Tela de cima | A tela de toque do Vita |
| Tela de baixo, ou **L2** + tela de cima | O painel traseiro |
| A engrenagem na tela de baixo, ou **Select + Start** | Configurações (o jogo pausa) |
| **Shake!**, na tela de baixo, ou **L2 + R2** | Sacode o Vita |
| **R2** + um analógico | Inclina o Vita para aquele lado |

## Créditos e licença

Feito com o [Nativ](https://github.com/TheLostPantheon/nativ), de TheLostPantheon; o lado Android vem do [doa5-v-arm](https://github.com/hjcoggan/doa5-v-arm), de hjcoggan. Este port acrescenta o lado do Thor ([nativ/](nativ), [patches/](patches)) e o [conversor](converter). E todos em [THIRD_PARTY.md](THIRD_PARTY.md).

Licença: [GPL-2.0 ou posterior](LICENSE). Para compilar: [docs/BUILD.md](docs/BUILD.md).

Tearaway, da Media Molecule, pertence à Sony Interactive Entertainment. Parte de [AYN Thor Dual-Screen Games](https://github.com/aynthor-recomps/aynthor-dualscreen-recomps). Sem ligação com a Sony ou a AYN.
