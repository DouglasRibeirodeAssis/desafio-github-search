# desafio-github-search
Criando um App Android para compartilhar seu portfolio de projeto 

Criar um App Android simples que armazene um usuário do GitHub (informado em uma tela inicial) e liste todos os seus repositórios públicos. Garanta que o nome do usuário seja salvo e o App tenha a capacidade de redefinir essa informação.

![image](https://user-images.githubusercontent.com/5827265/188474294-4472bcc0-24ee-4ccd-80a8-7cee0372e7fa.png)


## Solução do desafio

Aplicativo Kotlin com layouts XML, Retrofit, Gson, RecyclerView e SharedPreferences. Informe o login do GitHub e toque em **Confirmar**. O login é persistido localmente e consultado novamente ao abrir o aplicativo. **Redefinir usuário** limpa o login e os resultados. Toque em um repositório para abri-lo no navegador ou no ícone de compartilhamento para enviar seu link.

A consulta pública não exige token e segue a paginação da API (100 itens por página). O aplicativo apresenta estados de carregamento, lista vazia, falha de conexão, usuário inexistente e limite de acesso. A API pública possui limites de requisições.

## Executar

1. Abra esta pasta no Android Studio.
2. Para a configuração original (AGP 7.2.2 / Gradle 7.3.3), selecione JDK 11 como Gradle JDK em Settings > Build, Execution, Deployment > Build Tools > Gradle.
3. Instale o Android SDK 32 e sincronize o Gradle.
4. Execute em um emulador ou aparelho conectado à internet.

## Roteiro de validação manual

- Buscar um usuário público existente e verificar os nomes dos repositórios.
- Fechar e reabrir o app; conferir se o usuário foi restaurado.
- Abrir um repositório e compartilhar seu endereço.
- Redefinir o usuário e conferir se a lista e o campo foram limpos.
- Buscar um usuário inexistente e testar sem conexão.
- Buscar um usuário com mais de 100 repositórios para conferir a paginação.

A configuração original de build foi preservada. A compilação e os testes em dispositivo precisam ser realizados no Android Studio; o ambiente de edição não dispõe do Android SDK.
