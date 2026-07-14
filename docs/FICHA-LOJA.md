# Ficha da loja — textos prontos

Copie e cole no Play Console. Ajuste o que quiser.

## Nome do app (máx. 30 caracteres)

```
360Sensor
```

## Descrição breve (máx. 80 caracteres)

```
Veja todos os sensores do seu celular ao vivo: luz, ruído, GPS, barômetro e mais.
```

## Descrição completa (máx. 4000 caracteres)

```
O 360Sensor mostra, numa única tela e em tempo real, todas as entradas que o seu
aparelho é capaz de medir.

A maioria dos apps lê um sensor por vez. O 360Sensor é um agregador: ele junta
várias fontes do Android e apresenta cada leitura de forma clara e organizada.

O QUE VOCÊ VÊ

• Movimento — acelerômetro, giroscópio, gravidade, contador de passos
• Posição — magnetômetro (bússola), vetor de rotação
• Ambiente — luz (lux), proximidade, barômetro (pressão), temperatura, umidade
• Áudio — nível de ruído do microfone em decibéis (dB)
• Localização — latitude, longitude, altitude e velocidade via GPS
• Sistema — bateria e tipo de rede

DETECÇÃO AUTOMÁTICA

O app descobre sozinho quais sensores o seu aparelho possui e mostra só o que
existe. Em um celular com barômetro, você vê a pressão; sem barômetro, o item
simplesmente não aparece.

PRIVACIDADE EM PRIMEIRO LUGAR

Tudo é processado no seu aparelho. O 360Sensor NÃO coleta, NÃO armazena e NÃO
envia nenhum dado para servidores. O microfone é usado apenas para calcular o
nível de ruído ao vivo — nenhum áudio é gravado ou salvo. A localização é exibida
na tela e nunca sai do dispositivo.

IDEAL PARA

• Curiosos que querem entender o que o celular mede
• Estudantes e professores de física e eletrônica
• Diagnóstico rápido de sensores do aparelho
• Medições simples de luz, ruído e pressão

Sem anúncios. Sem cadastro. Sem coleta de dados.
```

## Justificativa de permissões (para o formulário de permissões sensíveis)

**Microfone (RECORD_AUDIO)**
```
O microfone é usado exclusivamente para medir o nível de ruído ambiente em tempo
real (em decibéis). O app processa a amplitude do sinal no próprio aparelho para
calcular o valor exibido. Nenhum áudio é gravado, armazenado ou transmitido.
```

**Localização (ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION)**
```
A localização é usada para exibir latitude, longitude, altitude e velocidade
atuais como leituras de sensor. Os dados são mostrados apenas na tela, em tempo
real, e nunca são armazenados nem enviados para fora do aparelho.
```

## Segurança de dados (resumo para o questionário)

- Coleta de dados: **Não**
- Compartilhamento de dados: **Não**
- Dados processados apenas no dispositivo, de forma efêmera.
- Localização e microfone são acessados em tempo de execução, mas não persistidos.

## Categoria sugerida

- Categoria: **Ferramentas**
- Tags: sensores, medição, luz, ruído, GPS, barômetro
