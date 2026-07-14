# Publicação na Google Play — passo a passo

Este guia leva o 360Sensor do código até a loja. As etapas de **build assinado**
rodam na sua máquina; as de **envio** acontecem no Play Console (web), autenticado
com sua conta Google.

> Por que não dá para automatizar 100%: a **conta de desenvolvedor** e a **chave
> de assinatura** são sua identidade — quem as tem publica em seu nome. Elas devem
> ficar só com você.

---

## 1. Conta de desenvolvedor (uma vez)

1. Acesse <https://play.google.com/console> e registre-se como desenvolvedor.
2. Pague a taxa única de **US$ 25**.
3. Complete verificação de identidade (documento) — hoje é obrigatório.

## 2. Gerar a chave de assinatura (uma vez)

A chave (`.jks`) assina o app. **Guarde-a e às senhas com segurança** — se perder,
não consegue mais publicar atualizações do mesmo app.

```bash
keytool -genkeypair -v \
  -keystore release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias sensor360
```

Responda ao seu nome/organização e defina as senhas.

> **Recomendado:** ative o **Play App Signing** no Console. Você sobe uma chave de
> *upload* e o Google guarda a chave de assinatura final — se você perder a de
> upload, dá para recuperar. É o padrão atual.

## 3. Ligar a assinatura ao build

Na raiz do projeto, copie o exemplo e preencha:

```bash
cp keystore.properties.example keystore.properties
```

```properties
storeFile=/caminho/absoluto/para/release.jks
storePassword=SUA_SENHA_DO_STORE
keyAlias=sensor360
keyPassword=SUA_SENHA_DA_CHAVE
```

`keystore.properties`, `*.jks` e `*.keystore` já estão no `.gitignore` — **nunca
commite esses arquivos**. O `app/build.gradle.kts` lê esse arquivo e assina o
release automaticamente quando ele existe.

## 4. Gerar o pacote para a loja (`.aab`)

```bash
./gradlew bundleRelease
```

Saída: `app/build/outputs/bundle/release/app-release.aab`

Confira que ficou assinado:

```bash
# opcional: valida a assinatura
jarsigner -verify -verbose app/build/outputs/bundle/release/app-release.aab
```

> A cada nova versão, incremente `versionCode` (inteiro, sempre maior) e
> `versionName` (texto) no `app/build.gradle.kts`.

## 5. Criar o app no Play Console

1. **Criar app** → nome "360Sensor", idioma padrão Português (Brasil), tipo App,
   gratuito.
2. Preencha o painel **"Configurar seu app"**:
   - **Política de privacidade**: hospede o texto de [PRIVACIDADE.md](PRIVACIDADE.md)
     numa URL pública (GitHub Pages, seu site) e cole o link.
   - **Acesso ao app**: sem login → "Todas as funcionalidades disponíveis sem
     restrição".
   - **Anúncios**: não contém anúncios.
   - **Classificação de conteúdo**: responda o questionário (o app não tem
     conteúdo sensível → tende a "Livre").
   - **Público-alvo**: defina faixa etária.
   - **Segurança de dados**: declare o uso de **localização** e **microfone**.
     Ponto-chave e verdadeiro para este app: os dados **não saem do aparelho** —
     nada é coletado nem enviado a servidores. Marque "não coleta/compartilha".
   - **Permissões sensíveis**: justifique microfone e localização (texto pronto
     em [FICHA-LOJA.md](FICHA-LOJA.md)).

## 6. Ficha da loja

Em **Presença na loja → Ficha principal da loja**, cole os textos de
[FICHA-LOJA.md](FICHA-LOJA.md) e envie os elementos gráficos:

- **Ícone**: 512×512 PNG (32-bit). Reaproveite a arte do ícone adaptativo.
- **Gráfico de destaque**: 1024×500 PNG/JPG.
- **Screenshots do telefone**: mínimo 2 (2–8 recomendado). Rode o app e capture.

## 7. Enviar para revisão

1. **Produção → Criar nova versão** (ou teste **Interno** primeiro — recomendado).
2. Faça upload do `app-release.aab`.
3. Preencha as **notas da versão**.
4. **Revisar versão → Iniciar lançamento para produção**.

A revisão do Google costuma levar de algumas horas a alguns dias.

---

## Checklist rápido

- [ ] Conta de desenvolvedor criada e verificada
- [ ] `release.jks` gerado e guardado com segurança
- [ ] `keystore.properties` preenchido (e **não** commitado)
- [ ] `./gradlew bundleRelease` gerou o `.aab` assinado
- [ ] Política de privacidade publicada numa URL
- [ ] Segurança de dados declarada (localização + microfone; sem coleta)
- [ ] Ícone 512×512, destaque 1024×500, ≥2 screenshots
- [ ] `.aab` enviado + notas da versão + lançamento iniciado
