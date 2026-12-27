# Política de Privacidade — TreadPsi

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de Contato:** maanindersinghsidhu@gmail.com  
**ID do Pacote:** `com.northfield.treadpsi`

## 1. Compromisso de Privacidade Offline
O TreadPsi foi projetado para funcionar 100% offline em sua calculadora de pressão, matriz de marchas e odômetro de cera.
- **Zero Anúncios e SDKs de Análise:** O TreadPsi não contém SDKs de publicidade ou rastreadores comportamentais.
- **Zero Permissões Sensíveis:** O TreadPsi não solicita localização, contatos, microfone, câmera ou armazenamento amplo. Ao importar uma foto para o scanner IA opcional, ele utiliza o seletor de fotos sem permissões do Android para acessar apenas a imagem escolhida.

## 2. Dados Armazenados Localmente no Dispositivo
Seus perfis de bicicleta, pesos, geometria de aros e pneus, dentes de transmissão, histórico de cera e preferências são salvos localmente em um banco de dados Room SQLite e Jetpack DataStore. Você pode exportar seus dados como backups CSV ou JSON ou excluir bicicletas a qualquer momento.

## 3. Serviços Opcionais Pro
Se você optar por usar os recursos opcionais do TreadPsi Pro:
- **Google Play Billing:** Assinaturas são processadas diretamente pelo Google Play. O TreadPsi nunca vê ou armazena números de cartões de pagamento.
- **Leitor IA de Flanco e Transmissão (Pro):** As fotos selecionadas são enviadas diretamente ao Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para extrair as especificações para o perfil da sua bike ativa.
- **Sincronização em Nuvem Opcional (Pro):** Se você optar por entrar com o Google nos Ajustes, seus dados são criptografados e armazenados em um banco de dados Cloud Firestore isolado (`fleet-03-maani` / `tread-psi`) vinculado exclusivamente ao seu ID de usuário (`/users/{uid}/...`). Você pode sair ou interromper a sincronização quando quiser.

## 4. Exclusão de Dados e Suporte
Para solicitar a exclusão de dados sincronizados na nuvem ou tirar dúvidas de privacidade, entre em contato com **maanindersinghsidhu@gmail.com** ou escreva para Northfield Software LTD, 89 Queens Head Road, Birmingham, Reino Unido.