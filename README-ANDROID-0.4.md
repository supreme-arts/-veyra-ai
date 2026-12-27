# Veyra AI — Android Alpha 0.4
Versão 0.4.0-alpha • versionCode 4 • pacote ai.veyra.mobile

## Novidades
- Identidade visual original: V em gradiente violeta, ícone adaptativo e marca de abertura.
- Intro nativa com órbitas, brilho, revelação da marca e transição suave; respeita animações desativadas no Android.
- Nova tela de chat e tipografia Open Sans embarcada (licença no APK).
- Menu lateral com histórico, pesquisa e nova conversa.
- Painéis próprios para modelos, conta, exclusão e atualizações.
- Mantém Supabase Auth, histórico sincronizado, anexos de texto, raciocínio e seleção de modelo.

## Compilar no GitHub Codespaces
Envie o ZIP à raiz do repositório existente e execute:

```bash
unzip -o Veyra_AI_Android_Alpha_0.4.zip
git add android .github/workflows/android.yml README-ANDROID-0.4.md
git commit -m "Veyra Android Alpha 0.4 - novo design"
git push
```

A ação Build Veyra Android gera o artefato Veyra-Android-0.4.
Em Actions, selecione a execução bem-sucedida e baixe o artefato.
Extraia Veyra_AI_0.4.apk do artefato.

## Atualização
O app consulta https://veyraaigg.netlify.app/app-release.json e exibe a nova versão somente se o manifest oficial indicar versionCode maior que o instalado.
Para notificar versões antigas sobre a 0.4, publique primeiro o APK real e depois atualize o manifest no site. Use a mesma chave de assinatura do APK já instalado; APKs assinados com chaves diferentes não podem atualizar um ao outro.
O GitHub workflow preserva os secrets de assinatura de release existentes. Sem eles, gera um APK debug (a chave debug do runner pode variar).
Não inclua segredos de APIs ou keystores no repositório.

## Validação
Sintaxe Java 17 e XML conferidos. A compilação Android e teste em dispositivo devem ser executados no GitHub Actions/Android; este pacote entrega o código-fonte, não um APK compilado.
