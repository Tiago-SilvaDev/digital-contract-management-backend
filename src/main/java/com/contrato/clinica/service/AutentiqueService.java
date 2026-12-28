package com.contrato.clinica.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Service
public class AutentiqueService {

    private final RestClient autentiqueRestClient;
    private final ObjectMapper objectMapper;

    // true = documentos de teste (sem valor legal). false = produção.
    @Value("${autentique.sandbox:true}")
    private boolean sandbox;

    // true = a Autentique confere o CPF do signatário (mais seguro, mas
    // pode pedir cadastro/senha). false = não exige CPF no signatário.
    @Value("${autentique.exigircpf:true}")
    private boolean exigirCpf;

    // true = pede à Autentique para não coletar CPF e data de nascimento
    // na tela de assinatura. Pode exigir plano corporativo.
    @Value("${autentique.ignorarcpfnascimento:false}")
    private boolean ignorarCpfNascimento;

    // true = o signatário é cadastrado com o e-mail do paciente (a Autentique
    // envia o link por e-mail e pode pedir confirmação por e-mail).
    // false = o signatário vai só com o nome e assina direto pelo link.
    @Value("${autentique.enviaremail:true}")
    private boolean enviarEmail;

    public AutentiqueService(
            RestClient autentiqueRestClient,
            ObjectMapper objectMapper) {

        this.autentiqueRestClient = autentiqueRestClient;
        this.objectMapper = objectMapper;
    }

    // BUSCAR USUÁRIO ATUAL
    public Map<String, Object> buscarUsuarioAtual() {

        String query = """
                query {
                    me {
                        id
                        name
                        email
                    }
                }
                """;

        return autentiqueRestClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", query))
                .retrieve()
                .body(Map.class);
    }

    // ENVIAR PDF PARA AUTENTIQUE
    public Map<String, Object> enviarPdf(
            byte[] arquivo,
            String nomeArquivo,
            String nomePaciente,
            String email,
            String cpf,
            int paginaAssinatura,
            double xAssinatura,
            double yAssinatura) {

        String query = """
                mutation CreateDocumentMutation(
                    $document: DocumentInput!,
                    $signers: [SignerInput!]!,
                    $file: Upload!
                ) {
                    createDocument(
                        document: $document,
                        signers: $signers,
                        file: $file,
                        sandbox: SANDBOX_PLACEHOLDER
                    ) {
                        id
                        name
                        signatures {
                            public_id
                            name
                            email
                            action {
                                name
                            }
                            link {
                                short_link
                            }
                        }
                    }
                }
                """.replace("SANDBOX_PLACEHOLDER", String.valueOf(sandbox));

        Map<String, Object> document = new LinkedHashMap<>();
        document.put("name", nomeArquivo);

        if (ignorarCpfNascimento) {
            document.put("ignore_cpf", true);
            document.put("ignore_birthdate", true);
        }

        // Posição da assinatura do paciente (x e y em % da página).
        Map<String, Object> posicao = new LinkedHashMap<>();
        posicao.put("x", String.format(Locale.US, "%.1f", xAssinatura));
        posicao.put("y", String.format(Locale.US, "%.1f", yAssinatura));
        posicao.put("z", paginaAssinatura);
        posicao.put("element", "SIGNATURE");

        Map<String, Object> signer = new LinkedHashMap<>();

        // Com e-mail, a Autentique também envia o link por e-mail.
        // Sem e-mail, o signatário é identificado só pelo nome e assina
        // pelo link que o sistema entrega ao paciente na tela.
        if (enviarEmail && email != null && !email.isBlank()) {
            signer.put("email", email.trim());
        } else {
            signer.put("name", nomePaciente);
        }

        signer.put("action", "SIGN");
        signer.put("positions", List.of(posicao));

        // Opcional: exige o CPF do paciente na Autentique. Só quem tem esse
        // CPF consegue assinar, mas a tela pode pedir cadastro e senha.
        if (exigirCpf) {

            String cpfNumeros = cpf == null ? "" : cpf.replaceAll("\\D", "");

            if (cpfNumeros.length() != 11) {
                throw new IllegalStateException(
                        "O CPF do paciente é obrigatório e deve ter 11 dígitos "
                                + "para a assinatura."
                );
            }

            signer.put("configs", Map.of("cpf", cpfNumeros));
        }

        Map<String, Object> variables = new LinkedHashMap<>();
        variables.put("document", document);
        variables.put("signers", List.of(signer));
        variables.put("file", null);

        Map<String, Object> operations = Map.of(
                "query", query,
                "variables", variables
        );

        String operationsJson =
                objectMapper.writeValueAsString(operations);

        String mapJson = """
                {
                    "file": ["variables.file"]
                }
                """;

        ByteArrayResource recursoPdf = new ByteArrayResource(arquivo) {

            @Override
            public String getFilename() {
                return nomeArquivo;
            }
        };

        HttpHeaders headersArquivo = new HttpHeaders();

        headersArquivo.setContentType(MediaType.APPLICATION_PDF);

        headersArquivo.setContentDispositionFormData(
                "file",
                nomeArquivo
        );

        HttpEntity<ByteArrayResource> parteArquivo =
                new HttpEntity<>(recursoPdf, headersArquivo);

        MultiValueMap<String, Object> formulario =
                new LinkedMultiValueMap<>();

        formulario.add("operations", operationsJson);
        formulario.add("map", mapJson);
        formulario.add("file", parteArquivo);

        return autentiqueRestClient.post()
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(formulario)
                .retrieve()
                .body(Map.class);
    }

    // BUSCAR DOCUMENTO PELO ID
    public Map<String, Object> buscarDocumento(String documentoId) {

        String query = """
                query {
                    document(id: "%s") {
                        id
                        name
                        created_at
                        files {
                            original
                            signed
                            pades
                        }
                        signatures {
                            public_id
                            name
                            email
                            created_at
                            action {
                                name
                            }
                            signed {
                                created_at
                            }
                            rejected {
                                created_at
                            }
                        }
                    }
                }
                """.formatted(documentoId);

        Map<String, Object> requisicao = Map.of(
                "query", query
        );

        return autentiqueRestClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(requisicao)
                .retrieve()
                .body(Map.class);
    }

    // RECUPERAR LINK DE ASSINATURA DE DOCUMENTO EXISTENTE
    public String obterLinkAssinaturaExistente(String documentoId) {

        if (documentoId == null || documentoId.isBlank()) {
            throw new IllegalArgumentException(
                    "O identificador do documento não foi informado."
            );
        }

        Map<String, Object> respostaDocumento =
                buscarDocumento(documentoId);

        validarRespostaAutentique(
                respostaDocumento,
                "Não foi possível consultar o documento na Autentique."
        );

        Map<?, ?> data = obterMapa(
                respostaDocumento.get("data"),
                "A resposta não contém os dados do documento."
        );

        Map<?, ?> documento = obterMapa(
                data.get("document"),
                "Documento não encontrado na Autentique."
        );

        Object assinaturasObjeto = documento.get("signatures");

        if (!(assinaturasObjeto instanceof List<?> assinaturas)
                || assinaturas.isEmpty()) {

            throw new IllegalStateException(
                    "O documento não possui signatários cadastrados."
            );
        }

        // PROCURAR UM SIGNATÁRIO COM AÇÃO DEFINIDA E ASSINATURA PENDENTE
        Map<?, ?> assinaturaEscolhida = null;

        for (Object item : assinaturas) {

            if (!(item instanceof Map<?, ?> assinatura)) {
                continue;
            }

            // Verificar se possui identificador.
            if (assinatura.get("public_id") == null) {
                continue;
            }

            // Ignorar assinaturas sem ação definida.
            Object actionObjeto = assinatura.get("action");

            if (!(actionObjeto instanceof Map<?, ?> action)) {
                continue;
            }

            Object nomeAcao = action.get("name");

            if (nomeAcao == null || nomeAcao.toString().isBlank()) {
                continue;
            }

            // Considerar somente quem realmente precisa assinar.
            if (!"SIGN".equals(nomeAcao.toString())) {
                continue;
            }

            // Ignorar quem já assinou.
            if (assinatura.get("signed") != null) {
                continue;
            }

            // Ignorar quem recusou.
            if (assinatura.get("rejected") != null) {
                continue;
            }

            assinaturaEscolhida = assinatura;
            break;
        }

        if (assinaturaEscolhida == null) {
            throw new IllegalStateException(
                    "Não foi encontrado um signatário com ação SIGN "
                            + "e assinatura pendente."
            );
        }

        String publicId =
                assinaturaEscolhida.get("public_id").toString();

        // GERAR LINK PARA O SIGNATÁRIO EXISTENTE
        String query = """
                mutation {
                    createLinkToSignature(
                        public_id: "%s"
                    ) {
                        short_link
                    }
                }
                """.formatted(publicId);

        Map<String, Object> requisicao = Map.of(
                "query", query
        );

        Map<String, Object> respostaLink =
                autentiqueRestClient.post()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requisicao)
                        .retrieve()
                        .body(Map.class);

        validarRespostaAutentique(
                respostaLink,
                "A Autentique não conseguiu gerar o link de assinatura."
        );

        Map<?, ?> dataLink = obterMapa(
                respostaLink.get("data"),
                "A resposta não contém os dados do link."
        );

        Map<?, ?> resultado = obterMapa(
                dataLink.get("createLinkToSignature"),
                "Não foi possível recuperar o link de assinatura."
        );

        Object shortLink = resultado.get("short_link");

        if (shortLink == null || shortLink.toString().isBlank()) {
            throw new IllegalStateException(
                    "A Autentique retornou um link vazio."
            );
        }

        return shortLink.toString();
    }

    // VALIDAR RESPOSTA DA AUTENTIQUE
    private void validarRespostaAutentique(
            Map<String, Object> resposta,
            String mensagem) {

        if (resposta == null) {
            throw new IllegalStateException(mensagem);
        }

        if (resposta.containsKey("errors")) {

            Object erros = resposta.get("errors");

            throw new IllegalStateException(
                    mensagem + " Detalhes: " + erros
            );
        }
    }

    // CONVERTER OBJETO PARA MAPA
    private Map<?, ?> obterMapa(
            Object objeto,
            String mensagem) {

        if (!(objeto instanceof Map<?, ?> mapa)) {
            throw new IllegalStateException(mensagem);
        }

        return mapa;
    }

    // OBTER URL DO PDF ASSINADO
    public String obterUrlPdfAssinado(
            Map<String, Object> resposta) {

        validarRespostaAutentique(
                resposta,
                "A Autentique retornou um erro ao consultar o documento."
        );

        Map<?, ?> data = obterMapa(
                resposta.get("data"),
                "A resposta não contém os dados do documento."
        );

        Map<?, ?> documento = obterMapa(
                data.get("document"),
                "Documento não encontrado na Autentique."
        );

        Map<?, ?> arquivos = obterMapa(
                documento.get("files"),
                "A Autentique não retornou os arquivos."
        );

        Object urlAssinado = arquivos.get("signed");

        if (urlAssinado == null || urlAssinado.toString().isBlank()) {
            throw new IllegalStateException(
                    "O PDF assinado ainda não está disponível."
            );
        }

        return urlAssinado.toString();
    }

    // BAIXAR PDF ASSINADO
    public byte[] baixarPdfAssinado(
            Map<String, Object> resposta) {

        String urlPdf = obterUrlPdfAssinado(resposta);

        byte[] arquivoPdf = RestClient.create()
                .get()
                .uri(urlPdf)
                .accept(MediaType.APPLICATION_PDF)
                .retrieve()
                .body(byte[].class);

        if (arquivoPdf == null || arquivoPdf.length == 0) {
            throw new IllegalStateException(
                    "Não foi possível baixar o PDF assinado."
            );
        }

        if (arquivoPdf.length < 5
                || arquivoPdf[0] != '%'
                || arquivoPdf[1] != 'P'
                || arquivoPdf[2] != 'D'
                || arquivoPdf[3] != 'F'
                || arquivoPdf[4] != '-') {

            throw new IllegalStateException(
                    "O arquivo retornado pela Autentique não é um PDF válido."
            );
        }

        System.out.println(
                "PDF ASSINADO BAIXADO. TAMANHO: "
                        + arquivoPdf.length + " bytes"
        );

        return arquivoPdf;
    }

    // OBTER ID DO DOCUMENTO
    public String obterIdDocumento(Map<String, Object> resposta) {

        validarRespostaAutentique(
                resposta,
                "A Autentique não retornou uma resposta válida."
        );

        Map<?, ?> data = obterMapa(
                resposta.get("data"),
                "A resposta não contém os dados do documento."
        );

        Map<?, ?> documento = obterMapa(
                data.get("createDocument"),
                "Não foi possível localizar o documento criado."
        );

        Object id = documento.get("id");

        if (id == null || id.toString().isBlank()) {
            throw new IllegalStateException(
                    "Não foi possível obter o ID do documento."
            );
        }

        return id.toString();
    }

    // OBTER LINK DE ASSINATURA DA RESPOSTA DE CRIAÇÃO
    public String obterLinkAssinatura(
            Map<String, Object> resposta) {

        if (resposta == null || resposta.containsKey("errors")) {
            return null;
        }

        Object dataObjeto = resposta.get("data");

        if (!(dataObjeto instanceof Map<?, ?> data)) {
            return null;
        }

        Object documentoObjeto = data.get("createDocument");

        if (!(documentoObjeto instanceof Map<?, ?> documento)) {
            return null;
        }

        Object assinaturasObjeto = documento.get("signatures");

        if (!(assinaturasObjeto instanceof List<?> assinaturas)
                || assinaturas.isEmpty()) {
            return null;
        }

        for (Object item : assinaturas) {

            if (!(item instanceof Map<?, ?> assinatura)) {
                continue;
            }

            Object linkObjeto = assinatura.get("link");

            if (!(linkObjeto instanceof Map<?, ?> link)) {
                continue;
            }

            Object shortLink = link.get("short_link");

            if (shortLink != null && !shortLink.toString().isBlank()) {
                return shortLink.toString();
            }
        }

        return null;
    }
}