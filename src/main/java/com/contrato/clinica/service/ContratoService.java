package com.contrato.clinica.service;

import com.contrato.clinica.dto.FinalizarAtendimentoRequest;
import com.contrato.clinica.exception.ClienteNaoEncontradoException;
import com.contrato.clinica.model.Cliente;
import com.contrato.clinica.model.Contrato;
import com.contrato.clinica.repository.ClienteRepository;
import com.contrato.clinica.repository.ContratoRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContratoService {

    private final ContratoRepository contratoRepository;
    private final ClienteRepository clienteRepository;
    private final ContratoPdfService contratoPdfService;
    private final AutentiqueService autentiqueService;

    public ContratoService(
            ContratoRepository contratoRepository,
            ClienteRepository clienteRepository,
            ContratoPdfService contratoPdfService,
            AutentiqueService autentiqueService) {

        this.contratoRepository = contratoRepository;
        this.clienteRepository = clienteRepository;
        this.contratoPdfService = contratoPdfService;
        this.autentiqueService = autentiqueService;
    }

    // CRIAR CONTRATO
    @Transactional
    public Contrato criarContrato(
            String nomeCliente,
            String telefoneCliente,
            BigDecimal valor) {

        Contrato contrato = new Contrato();

        contrato.setNomeCliente(nomeCliente);
        contrato.setTelefoneCliente(telefoneCliente);
        contrato.setValor(valor);
        contrato.setStatus("AGUARDANDO_PREENCHIMENTO");
        contrato.setToken(UUID.randomUUID().toString());

        return contratoRepository.save(contrato);
    }

    // CRIAR CONTRATO VINCULADO A UM CLIENTE
    @Transactional
    public Contrato criarContrato(Long clienteId) {

        Cliente cliente = clienteRepository.findById(clienteId.intValue())
                .orElseThrow(() -> new ClienteNaoEncontradoException(
                        "Cliente não encontrado."
                ));

        Contrato contrato = new Contrato();

        contrato.setCliente(cliente);
        contrato.setNomeCliente(cliente.getNome());
        contrato.setTelefoneCliente(cliente.getTelefone());
        contrato.setStatus("PENDENTE");
        contrato.setToken(UUID.randomUUID().toString());

        return contratoRepository.save(contrato);
    }

    // FINALIZAR ATENDIMENTO: SALVAR TUDO E GERAR PDF
    @Transactional
    public Contrato finalizarAtendimento(
            String token,
            FinalizarAtendimentoRequest request) {

        Contrato contrato = buscarPorToken(token);

        if (!"AGUARDANDO_PREENCHIMENTO".equals(contrato.getStatus())
                && !"DADOS_PREENCHIDOS".equals(contrato.getStatus())) {

            throw new IllegalStateException(
                    "Não é possível finalizar este contrato no status atual."
            );
        }

        if (request == null
                || request.dadosCliente() == null
                || request.historicoSaude() == null) {

            throw new IllegalArgumentException(
                    "Os dados pessoais e o histórico de saúde são obrigatórios."
            );
        }

        String autorizacao = request.autorizacaoImagem();

        if (autorizacao == null
                || (!"SIM".equalsIgnoreCase(autorizacao.trim())
                && !"NAO".equalsIgnoreCase(autorizacao.trim()))) {

            throw new IllegalArgumentException(
                    "Informe SIM ou NAO para a autorização de imagem."
            );
        }

        Cliente cliente =
                obterClienteParaContrato(contrato, request.dadosCliente());

        copiarDadosCliente(request.dadosCliente(), cliente);

        cliente = clienteRepository.save(cliente);

        contrato.setCliente(cliente);
        contrato.setNomeCliente(cliente.getNome());
        contrato.setTelefoneCliente(cliente.getTelefone());

        FinalizarAtendimentoRequest.HistoricoSaude historico =
                request.historicoSaude();

        contrato.setTratamentoMedico(historico.tratamentoMedico());
        contrato.setMedicamentos(historico.medicamentos());
        contrato.setMedicamentosQuais(historico.medicamentosQuais());
        contrato.setDoenteOuHospitalizado(historico.doenteOuHospitalizado());
        contrato.setConvulsoes(historico.convulsoes());
        contrato.setProblemasSanguineos(historico.problemasSanguineos());
        contrato.setProblemasAnestesia(historico.problemasAnestesia());
        contrato.setTraumaFace(historico.traumaFace());
        contrato.setGravida(historico.gravida());
        contrato.setFebreReumatica(historico.febreReumatica());
        contrato.setProblemasCardiacos(historico.problemasCardiacos());
        contrato.setProblemasRenais(historico.problemasRenais());
        contrato.setProblemasGastricos(historico.problemasGastricos());
        contrato.setProblemasRespiratorios(historico.problemasRespiratorios());
        contrato.setDiabetes(historico.diabetes());
        contrato.setAids(historico.aids());
        contrato.setHipertensao(historico.hipertensao());
        contrato.setOutrasDoencas(historico.outrasDoencas());

        contrato.setAutorizacaoImagem(autorizacao.trim().toUpperCase());
        contrato.setStatus("DADOS_PREENCHIDOS");

        contratoRepository.saveAndFlush(contrato);

        return gerarESalvarPdf(token);
    }

    // CPF SOMENTE COM NÚMEROS
    private String somenteNumeros(String valor) {
        return valor == null ? null : valor.replaceAll("\\D", "");
    }

    // ESCOLHER O CLIENTE DO CONTRATO: UM MESMO CPF PODE TER VÁRIOS CONTRATOS
    private Cliente obterClienteParaContrato(
            Contrato contrato,
            Cliente dadosCliente) {

        String cpf = somenteNumeros(dadosCliente.getCpf());

        if (cpf != null && !cpf.isEmpty()) {

            Optional<Cliente> existente =
                    clienteRepository.findFirstByCpf(cpf);

            if (existente.isPresent()) {
                return existente.get();
            }
        }

        if (contrato.getCliente() != null) {
            return contrato.getCliente();
        }

        return new Cliente();
    }

    // COPIAR DADOS PESSOAIS DO CLIENTE
    private void copiarDadosCliente(Cliente origem, Cliente destino) {

        destino.setNome(origem.getNome());
        destino.setCpf(somenteNumeros(origem.getCpf()));
        destino.setRg(origem.getRg());
        destino.setTelefone(origem.getTelefone());
        destino.setEmail(origem.getEmail());
        destino.setCep(origem.getCep());
        destino.setEstado(origem.getEstado());
        destino.setCidade(origem.getCidade());
        destino.setBairro(origem.getBairro());
        destino.setLogradouro(origem.getLogradouro());
        destino.setNumero(origem.getNumero());
        destino.setComplemento(origem.getComplemento());
    }

    // PREENCHER OU ATUALIZAR DADOS DO CLIENTE
    @Transactional
    public Contrato preencherContrato(String token, Cliente dadosCliente) {

        Contrato contrato = buscarPorToken(token);

        if (!"AGUARDANDO_PREENCHIMENTO".equals(contrato.getStatus())
                && !"DADOS_PREENCHIDOS".equals(contrato.getStatus())) {

            throw new IllegalStateException(
                    "Este contrato não permite mais alterações."
            );
        }

        if (dadosCliente == null) {
            throw new IllegalArgumentException(
                    "Os dados do cliente são obrigatórios."
            );
        }

        validarSemDocumentoGerado(contrato);

        Cliente cliente =
                obterClienteParaContrato(contrato, dadosCliente);

        copiarDadosCliente(dadosCliente, cliente);

        cliente = clienteRepository.save(cliente);

        contrato.setCliente(cliente);
        contrato.setNomeCliente(cliente.getNome());
        contrato.setTelefoneCliente(cliente.getTelefone());

        contrato.setStatus("DADOS_PREENCHIDOS");

        return contratoRepository.save(contrato);
    }

    // SALVAR HISTÓRICO DE SAÚDE
    @Transactional
    public Contrato salvarHistoricoSaude(
            String token,
            FinalizarAtendimentoRequest.HistoricoSaude historico) {

        if (historico == null) {
            throw new IllegalArgumentException(
                    "O histórico de saúde não pode estar vazio."
            );
        }

        Contrato contrato = buscarPorToken(token);

        validarSemDocumentoGerado(contrato);

        if (!"AGUARDANDO_PREENCHIMENTO".equals(contrato.getStatus())
                && !"DADOS_PREENCHIDOS".equals(contrato.getStatus())) {

            throw new IllegalStateException(
                    "Não é possível alterar o histórico de saúde deste contrato."
            );
        }

        contrato.setTratamentoMedico(historico.tratamentoMedico());
        contrato.setMedicamentos(historico.medicamentos());
        contrato.setMedicamentosQuais(historico.medicamentosQuais());
        contrato.setDoenteOuHospitalizado(historico.doenteOuHospitalizado());
        contrato.setConvulsoes(historico.convulsoes());
        contrato.setProblemasSanguineos(historico.problemasSanguineos());
        contrato.setProblemasAnestesia(historico.problemasAnestesia());
        contrato.setTraumaFace(historico.traumaFace());
        contrato.setGravida(historico.gravida());
        contrato.setFebreReumatica(historico.febreReumatica());
        contrato.setProblemasCardiacos(historico.problemasCardiacos());
        contrato.setProblemasRenais(historico.problemasRenais());
        contrato.setProblemasGastricos(historico.problemasGastricos());
        contrato.setProblemasRespiratorios(historico.problemasRespiratorios());
        contrato.setDiabetes(historico.diabetes());
        contrato.setAids(historico.aids());
        contrato.setHipertensao(historico.hipertensao());
        contrato.setOutrasDoencas(historico.outrasDoencas());

        return contratoRepository.save(contrato);
    }

    // SALVAR AUTORIZAÇÃO DE IMAGEM
    @Transactional
    public Contrato salvarAutorizacaoImagem(
            String token,
            String autorizacaoImagem) {

        Contrato contrato = buscarPorToken(token);

        validarSemDocumentoGerado(contrato);

        if (!"AGUARDANDO_PREENCHIMENTO".equals(contrato.getStatus())
                && !"DADOS_PREENCHIDOS".equals(contrato.getStatus())) {

            throw new IllegalStateException(
                    "Não é possível alterar a autorização de imagem deste contrato."
            );
        }

        if (autorizacaoImagem == null
                || (!"SIM".equalsIgnoreCase(autorizacaoImagem.trim())
                && !"NAO".equalsIgnoreCase(autorizacaoImagem.trim()))) {

            throw new IllegalArgumentException(
                    "Informe SIM ou NAO para a autorização de imagem."
            );
        }

        contrato.setAutorizacaoImagem(
                autorizacaoImagem.trim().toUpperCase()
        );

        return contratoRepository.save(contrato);
    }

    // IMPEDIR ALTERAÇÕES DEPOIS QUE O DOCUMENTO FOI GERADO
    private void validarSemDocumentoGerado(Contrato contrato) {

        if (contrato.getArquivoPdf() != null
                || contrato.getAutentiqueDocumentoId() != null) {

            throw new IllegalStateException(
                    "Este contrato já possui um documento gerado e não pode ser alterado."
            );
        }
    }

    // GERAR PDF E ENVIAR PARA AUTENTIQUE
    @Transactional
    public Contrato gerarESalvarPdf(String token) {

        Contrato contrato = buscarPorToken(token);

        if (contrato.getCliente() == null) {
            throw new IllegalStateException(
                    "O contrato ainda não possui um cliente vinculado."
            );
        }

        // VERIFICAR SE JÁ EXISTE DOCUMENTO NA AUTENTIQUE
        if (contrato.getAutentiqueDocumentoId() != null
                && !contrato.getAutentiqueDocumentoId().isBlank()) {

            if (contrato.getLinkAssinatura() != null
                    && !contrato.getLinkAssinatura().isBlank()) {
                return contrato;
            }

            String linkAssinatura =
                    autentiqueService.obterLinkAssinaturaExistente(
                            contrato.getAutentiqueDocumentoId()
                    );

            contrato.setLinkAssinatura(linkAssinatura);

            if ("DOCUMENTO_CRIADO".equals(
                    contrato.getStatusAssinatura())) {
                contrato.setStatusAssinatura("AGUARDANDO_ASSINATURA");
            }

            return contratoRepository.save(contrato);
        }

        if (!"DADOS_PREENCHIDOS".equals(contrato.getStatus())) {
            throw new IllegalStateException(
                    "Não é possível gerar o PDF deste contrato no status atual."
            );
        }

        String cpfCliente = contrato.getCliente().getCpf();

        if (cpfCliente == null
                || cpfCliente.replaceAll("\\D", "").length() != 11) {
            throw new IllegalStateException(
                    "O CPF do paciente é obrigatório e deve ter 11 dígitos "
                            + "para gerar a assinatura."
            );
        }

        try {

            ContratoPdfService.PdfGerado pdfGerado =
                    contratoPdfService.gerarPdfComPosicao(contrato);

            byte[] arquivoPdf = pdfGerado.arquivo();

            contrato.setArquivoPdf(arquivoPdf);
            contrato = contratoRepository.save(contrato);

            String email = contrato.getCliente().getEmail();

            if (email == null || email.isBlank()) {
                throw new IllegalStateException(
                        "O cliente não possui e-mail cadastrado."
                );
            }

            System.out.println("========== ENVIANDO PDF PARA AUTENTIQUE ==========");

            Map<String, Object> resposta =
                    autentiqueService.enviarPdf(
                            arquivoPdf,
                            "Contrato_" + contrato.getNomeCliente() + ".pdf",
                            email,
                            contrato.getCliente().getCpf(),
                            pdfGerado.paginaAssinatura(),
                            pdfGerado.xAssinatura(),
                            pdfGerado.yAssinatura()
                    );

            String documentoId =
                    autentiqueService.obterIdDocumento(resposta);

            System.out.println("DOCUMENTO CRIADO: " + documentoId);

            contrato.setAutentiqueDocumentoId(documentoId);

            String linkAssinatura =
                    autentiqueService.obterLinkAssinatura(resposta);

            if (linkAssinatura == null || linkAssinatura.isBlank()) {

                System.out.println(
                        "Link não retornado na criação. Consultando assinatura..."
                );

                // O documento JÁ existe na Autentique. Se a consulta do link
                // falhar, o ID do documento precisa ser mantido para que a
                // próxima tentativa reaproveite este documento, em vez de
                // criar outro e enviar um segundo e-mail ao paciente.
                try {

                    linkAssinatura =
                            autentiqueService.obterLinkAssinaturaExistente(
                                    documentoId
                            );

                } catch (RuntimeException e) {

                    System.out.println(
                            "Não foi possível obter o link agora: "
                                    + e.getMessage()
                    );

                    linkAssinatura = null;
                }
            }

            if (linkAssinatura == null || linkAssinatura.isBlank()) {

                contrato.setStatusAssinatura("DOCUMENTO_CRIADO");

                return contratoRepository.save(contrato);
            }

            contrato.setLinkAssinatura(linkAssinatura);
            contrato.setStatusAssinatura("AGUARDANDO_ASSINATURA");

            return contratoRepository.save(contrato);

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Erro ao gerar o PDF do contrato.",
                    e
            );
        }
    }

    // SINCRONIZAR ASSINATURA COM AUTENTIQUE
    @Transactional
    public Contrato sincronizarAssinatura(Long id) {

        System.out.println("========== INICIANDO SINCRONIZAÇÃO ==========");

        Contrato contrato = buscarContratoPorId(id);

        String documentoId = contrato.getAutentiqueDocumentoId();

        if (documentoId == null || documentoId.isBlank()) {
            throw new IllegalStateException(
                    "Este contrato ainda não foi enviado para a Autentique."
            );
        }

        System.out.println("ID do contrato: " + id);
        System.out.println("Consultando documento na Autentique...");

        Map<String, Object> resposta =
                autentiqueService.buscarDocumento(documentoId);

        if (resposta == null || resposta.containsKey("errors")) {
            throw new IllegalStateException(
                    "Não foi possível consultar o documento na Autentique."
            );
        }

        Map<?, ?> data = (Map<?, ?>) resposta.get("data");

        if (data == null) {
            throw new IllegalStateException(
                    "A resposta da Autentique não contém os dados do documento."
            );
        }

        Map<?, ?> documento = (Map<?, ?>) data.get("document");

        if (documento == null) {
            throw new IllegalStateException(
                    "Documento não encontrado na Autentique."
            );
        }

        Object assinaturasObjeto = documento.get("signatures");

        if (!(assinaturasObjeto instanceof List<?> assinaturas)
                || assinaturas.isEmpty()) {

            throw new IllegalStateException(
                    "O documento não possui assinaturas."
            );
        }

        System.out.println(
                "Quantidade de assinaturas: " + assinaturas.size()
        );

        boolean todasAssinaram = true;

        // CORREÇÃO: contar somente quem realmente precisa assinar.
        int totalSignatarios = 0;

        for (Object item : assinaturas) {

            if (!(item instanceof Map<?, ?> assinatura)) {
                todasAssinaram = false;
                break;
            }

            // CORREÇÃO: ignorar quem não tem ação definida (dono da conta).
            if (!(assinatura.get("action") instanceof Map<?, ?> action)
                    || action.get("name") == null) {
                continue;
            }

            totalSignatarios++;

            Object assinaturaConcluida = assinatura.get("signed");

            System.out.println(
                    "Assinatura concluída: " + (assinaturaConcluida != null)
            );

            if (assinaturaConcluida == null) {
                todasAssinaram = false;
                break;
            }
        }

        // CORREÇÃO: sem nenhum signatário, não considerar como assinado.
        if (totalSignatarios == 0) {
            todasAssinaram = false;
        }

        System.out.println(
                "Todas as assinaturas concluídas: " + todasAssinaram
        );

        if (!todasAssinaram) {

            contrato.setStatusAssinatura("AGUARDANDO_ASSINATURA");

            System.out.println("Ainda existem assinaturas pendentes.");

            return contratoRepository.save(contrato);
        }

        System.out.println("Todas as assinaturas foram concluídas!");
        System.out.println("Baixando PDF assinado...");

        byte[] pdfAssinado =
                autentiqueService.baixarPdfAssinado(resposta);

        if (pdfAssinado == null || pdfAssinado.length == 0) {
            throw new IllegalStateException(
                    "A Autentique não retornou o PDF assinado."
            );
        }

        contrato.setArquivoPdfAssinado(pdfAssinado);
        contrato.setStatusAssinatura("ASSINADO");

        System.out.println("PDF assinado salvo no banco de dados.");
        System.out.println("========== SINCRONIZAÇÃO CONCLUÍDA ==========");

        return contratoRepository.save(contrato);
    }

    // LISTAR CONTRATOS
    public List<Contrato> listarContratos() {
        return contratoRepository.findAll();
    }

    // BUSCAR CONTRATO POR ID
    public Contrato buscarContratoPorId(Long id) {

        return contratoRepository.findById(id.intValue())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Contrato não encontrado."
                ));
    }

    // CANCELAR CONTRATO
    @Transactional
    public Contrato cancelarContrato(Long id) {

        Contrato contrato = buscarContratoPorId(id);

        contrato.setStatus("CANCELADO");

        return contratoRepository.save(contrato);
    }

    // EXCLUIR CONTRATO
    @Transactional
    public void excluirContrato(Long id) {

        Contrato contrato = buscarContratoPorId(id);

        if ("ASSINADO".equalsIgnoreCase(contrato.getStatusAssinatura())) {
            throw new IllegalStateException(
                    "Contratos assinados não podem ser excluídos."
            );
        }

        contratoRepository.delete(contrato);
    }

    // BUSCAR CONTRATO PELO TOKEN
    public Contrato buscarPorToken(String token) {

        return contratoRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Contrato não encontrado."
                ));
    }

    // BUSCAR PDF ASSINADO
    public byte[] buscarPdfAssinado(Long id) {

        Contrato contrato = buscarContratoPorId(id);

        byte[] pdf = contrato.getArquivoPdfAssinado();

        if (pdf == null || pdf.length == 0) {
            throw new IllegalStateException(
                    "O contrato ainda não possui PDF assinado."
            );
        }

        return pdf;
    }
}