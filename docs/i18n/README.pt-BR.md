# TreadPsi — Pressão de Pneus, Relação de Marchas e Cera

O **TreadPsi** (`com.northfield.treadpsi`) é um instrumento de telemetria ciclista de precisão desenvolvido em Kotlin nativo, Jetpack Compose e Material 3. Projetado para ciclistas de speed, gravel, MTB e urbanos que desejam física exata de pressão de pneus, tabelas de marchas e controle de correntes enceradas sem contas obrigatórias, anúncios ou travas de assinatura.

## Recursos Principales

### Versão Gratuita (100% Offline, Zero Anúncios, Sem Login Obrigatório)
- **Banco de Pressão de Pneus**: Modela distribuição de peso, expansão da carcaça por largura interna do aro, geometria de contato da roda (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), rigidez e limite de segurança hookless ETRTO (`72,5 PSI / 5,0 Bar`).
- **Matriz de Marchas e Velocidade**: Tabelas interactivas 1x e 2x mostrando relação, polegadas de desenvolvimento, ganho Sheldon Brown, velocidade por cadência e alertas de cruzamento de corrente.
- **Odômetro de Cera**: Registro rápido de pedal com multiplicadores de desgaste ambiental (`Seco`, `Poeira`, `Molhado`, `Lama`) e exportação CSV.
- **Widget de Tela Inicial e Atalho**: Pressão ativa e contagem regressiva de cera sempre visíveis.

### TreadPsi Pro (Google Play Billing v8)
- **Leitor IA de Flanco e Cassete** (`Gemini 2.5 Flash`): Importe uma foto do pneu ou cassete usando o seletor sem permissões do Android para preencher larguras ETRTO e dentes.
- **Garagem Multi-Bike Ilimitada e Rodízio de Corrente** (`Corrente A` ↔ `Corrente B`).
- **PDF de Consulta para o Tubo Superior**: Exporte adesivos de pressão e relações.
- **Sincronização Opcional em Nuvem**: Login com Google e backup em Cloud Firestore.

## Privacidade e Arquitetura
- **Zero Permissões Sensíveis**: Utiliza o seletor de fotos sem permissões do Android.
- **Armazenamento Local Offline**: Room SQLite + Jetpack DataStore.
- **13 Idiomas Suportados**: Português (Brasil), inglês, espanhol, francês, alemão, italiano, japonês, coreano, chinês simplificado, hindi, indonésio, turco e árabe (RTL).

## Licença e Desenvolvedor
Licenciado sob Apache-2.0 — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
Consulte [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md) para mais detalhes.