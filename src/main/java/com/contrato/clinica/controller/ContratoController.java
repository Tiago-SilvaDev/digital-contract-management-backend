package com.contrato.clinica.controller;

import com.contrato.clinica.dto.ClienteAdminResponse;
import com.contrato.clinica.dto.ContratoAdminDetalheResponse;
import com.contrato.clinica.dto.ContratoAdminResumoResponse;
import com.contrato.clinica.dto.ContratoCriadoResponse;
import com.contrato.clinica.dto.ContratoPublicoResponse;
import com.contrato.clinica.dto.CriarContratoRequest;
import com.contrato.clinica.dto.FinalizarAtendimentoRequest;
import com.contrato.clinica.model.Cliente;
import com.contrato.clinica.model.Contrato;
import com.contrato.clinica.service.ContratoService;
import com.contrato.clinica.service.EmailDominioService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contratos")
@CrossOrigin(origins = "http://localhost:4200")
public class ContratoController {

    private final ContratoService contratoService;
    private final EmailDominioService emailDominioService;

    public ContratoController(
            ContratoService contratoService,
            EmailDominioService emailDominioService) {

        this.contratoService = contratoService;
        this.emailDominioService = emailDominioService;
    }

    // CRIAR CONTRATO
    @PostMapping
    public ResponseEntity<ContratoCriadoResponse> criarContrato(
            @Valid @RequestBody CriarContratoRequest request) {

        Contrato contrato = contratoService.criarContrato(
                request.nomeCliente(),
                request.telefoneCliente(),
                request.valor()
        );

        ContratoCriadoResponse resposta = new ContratoCriadoResponse(
                contrato.getId(),
                contrato.getToken()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    // LISTAR TODOS OS CONTRATOS
    @GetMapping
    public ResponseEntity<List<ContratoAdminResumoResponse>> listarContratos() {

        List<Contrato> contratos = contratoService.listarContratos();

        List<ContratoAdminResumoResponse> resposta = contratos.stream()
                .map(this::converterParaResumo)
                .toList();

        return ResponseEntity.ok(resposta);
    }

    // CONVERTER CONTRATO PARA DTO DE RESUMO
    private ContratoAdminResumoResponse converterParaResumo(Contrato contrato) {

        String nomeCliente = contrato.getCliente() != null
                ? contrato.getCliente().getNome()
                : contrato.getNomeCliente();

        String telefoneCliente = contrato.getCliente() != null
                ? contrato.getCliente().getTelefone()
                : contrato.getTelefoneCliente();

        return new ContratoAdminResumoResponse(
                contrato.getId(),
                nomeCliente,
                telefoneCliente,
                contrato.getValor(),
                contrato.getStatus(),
                contrato.getStatusAssinatura(),
                contrato.getDataCriacao()
        );
    }

    // BUSCAR CONTRATO PELO ID - DETALHES ADMINISTRATIVOS
    @GetMapping("/id/{id}")
    public ResponseEntity<ContratoAdminDetalheResponse> buscarContratoPorId(
            @PathVariable Long id) {

        Contrato contrato = contratoService.buscarContratoPorId(id);

        ClienteAdminResponse cliente = null;

        if (contrato.getCliente() != null) {

            Cliente dadosCliente = contrato.getCliente();

            cliente = new ClienteAdminResponse(
                    dadosCliente.getNome(),
                    dadosCliente.getCpf(),
                    dadosCliente.getRg(),
                    dadosCliente.getTelefone(),
                    dadosCliente.getEmail(),
                    dadosCliente.getCep(),
                    dadosCliente.getEstado(),
                    dadosCliente.getCidade(),
                    dadosCliente.getBairro(),
                    dadosCliente.getLogradouro(),
                    dadosCliente.getNumero(),
                    dadosCliente.getComplemento()
            );
        }

        ContratoAdminDetalheResponse resposta = new ContratoAdminDetalheResponse(
                contrato.getId(),
                contrato.getNomeCliente(),
                contrato.getTelefoneCliente(),
                contrato.getValor(),
                contrato.getStatus(),
                contrato.getStatusAssinatura(),
                contrato.getDataCriacao(),
                cliente,
                contrato.getTratamentoMedico(),
                contrato.getMedicamentos(),
                contrato.getMedicamentosQuais(),
                contrato.getDoenteOuHospitalizado(),
                contrato.getConvulsoes(),
                contrato.getProblemasSanguineos(),
                contrato.getProblemasAnestesia(),
                contrato.getTraumaFace(),
                contrato.getGravida(),
                contrato.getFebreReumatica(),
                contrato.getProblemasCardiacos(),
                contrato.getProblemasRenais(),
                contrato.getProblemasGastricos(),
                contrato.getProblemasRespiratorios(),
                contrato.getDiabetes(),
                contrato.getAids(),
                contrato.getHipertensao(),
                contrato.getOutrasDoencas(),
                contrato.getAutorizacaoImagem()
        );

        return ResponseEntity.ok(resposta);
    }

    // VISUALIZAR PDF ORIGINAL PELO ID
    @GetMapping(
            value = "/{id}/pdf-original",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> visualizarPdfOriginal(
            @PathVariable Integer id) {

        Contrato contrato = contratoService.buscarContratoPorId(id.longValue());

        byte[] pdf = contrato.getArquivoPdf();

        if (pdf == null || pdf.length == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename("contrato-original-" + id + ".pdf")
                                .build()
                                .toString()
                )
                .cacheControl(CacheControl.noStore())
                .body(pdf);
    }

    // CANCELAR CONTRATO
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<Contrato> cancelarContrato(
            @PathVariable Long id) {

        Contrato contrato = contratoService.cancelarContrato(id);

        return ResponseEntity.ok(contrato);
    }

    // EXCLUIR CONTRATO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirContrato(
            @PathVariable Long id) {

        contratoService.excluirContrato(id);

        return ResponseEntity.noContent().build();
    }

    // CRIAR CONTRATO PARA CLIENTE
    @PostMapping("/{clienteId}")
    public ResponseEntity<Contrato> criarContratoParaCliente(
            @PathVariable Long clienteId) {

        Contrato contrato = contratoService.criarContrato(clienteId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(contrato);
    }

    // BUSCAR CONTRATO PELO TOKEN PÚBLICO
    @GetMapping("/publico/{token}")
    public ResponseEntity<ContratoPublicoResponse> buscarContratoPorToken(
            @PathVariable String token) {

        Contrato c = contratoService.buscarPorToken(token);
        Cliente d = c.getCliente();

        ClienteAdminResponse cliente = d == null ? null : new ClienteAdminResponse(
                d.getNome(),
                d.getCpf(),
                d.getRg(),
                d.getTelefone(),
                d.getEmail(),
                d.getCep(),
                d.getEstado(),
                d.getCidade(),
                d.getBairro(),
                d.getLogradouro(),
                d.getNumero(),
                d.getComplemento()
        );

        Map<String, Object> h = new LinkedHashMap<>();
        h.put("tratamentoMedico", c.getTratamentoMedico());
        h.put("medicamentos", c.getMedicamentos());
        h.put("medicamentosQuais", c.getMedicamentosQuais());
        h.put("doenteOuHospitalizado", c.getDoenteOuHospitalizado());
        h.put("convulsoes", c.getConvulsoes());
        h.put("problemasSanguineos", c.getProblemasSanguineos());
        h.put("problemasAnestesia", c.getProblemasAnestesia());
        h.put("traumaFace", c.getTraumaFace());
        h.put("gravida", c.getGravida());
        h.put("febreReumatica", c.getFebreReumatica());
        h.put("problemasCardiacos", c.getProblemasCardiacos());
        h.put("problemasRenais", c.getProblemasRenais());
        h.put("problemasGastricos", c.getProblemasGastricos());
        h.put("problemasRespiratorios", c.getProblemasRespiratorios());
        h.put("diabetes", c.getDiabetes());
        h.put("aids", c.getAids());
        h.put("hipertensao", c.getHipertensao());
        h.put("outrasDoencas", c.getOutrasDoencas());

        ContratoPublicoResponse resposta = new ContratoPublicoResponse(
                c.getNomeCliente(),
                c.getValor(),
                c.getStatus(),
                cliente,
                h,
                c.getAutorizacaoImagem(),
                c.getArquivoPdf() != null,
                c.getLinkAssinatura()
        );

        return ResponseEntity.ok(resposta);
    }

    // CONSULTAR STATUS DA ASSINATURA PELO TOKEN PÚBLICO
    @GetMapping("/publico/{token}/status-assinatura")
    public ResponseEntity<Map<String, Object>> consultarStatusAssinatura(
            @PathVariable String token) {

        Contrato contrato = contratoService.buscarPorToken(token);

        if ("AGUARDANDO_ASSINATURA".equals(contrato.getStatusAssinatura())) {

            try {

                contrato = contratoService.sincronizarAssinatura(
                        contrato.getId().longValue()
                );

            } catch (RuntimeException e) {

                System.out.println(
                        "Não foi possível sincronizar a assinatura: "
                                + e.getMessage()
                );
            }
        }

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put(
                "statusAssinatura",
                contrato.getStatusAssinatura() != null
                        ? contrato.getStatusAssinatura()
                        : ""
        );

        resposta.put(
                "linkAssinatura",
                contrato.getLinkAssinatura() != null
                        ? contrato.getLinkAssinatura()
                        : ""
        );

        return ResponseEntity.ok(resposta);
    }

    // VERIFICAR SE O DOMÍNIO DO E-MAIL EXISTE
    @GetMapping("/publico/verificar-email")
    public ResponseEntity<Map<String, Object>> verificarEmail(
            @RequestParam String email) {

        boolean valido = emailDominioService.dominioExiste(email);

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("valido", valido);

        resposta.put(
                "mensagem",
                valido
                        ? ""
                        : "Este e-mail parece não existir. "
                        + "Confira se digitou corretamente."
        );

        return ResponseEntity.ok(resposta);
    }

    // PREENCHER DADOS DO CLIENTE
    @PostMapping("/publico/{token}/preencher")
    public ResponseEntity<Void> preencherContrato(
            @PathVariable String token,
            @Valid @RequestBody Cliente cliente) {

        contratoService.preencherContrato(token, cliente);

        return ResponseEntity.noContent().build();
    }

    // SALVAR HISTÓRICO DE SAÚDE
    @PostMapping("/publico/{token}/historico-saude")
    public ResponseEntity<Void> salvarHistoricoSaude(
            @PathVariable String token,
            @RequestBody FinalizarAtendimentoRequest.HistoricoSaude historico) {

        contratoService.salvarHistoricoSaude(token, historico);

        return ResponseEntity.noContent().build();
    }

    // SALVAR AUTORIZAÇÃO DE IMAGEM
    @PutMapping("/publico/{token}/autorizacao-imagem")
    public ResponseEntity<Void> salvarAutorizacaoImagem(
            @PathVariable String token,
            @RequestBody String autorizacaoImagem) {

        contratoService.salvarAutorizacaoImagem(
                token,
                autorizacaoImagem.replace("\"", "")
        );

        return ResponseEntity.noContent().build();
    }

    // FINALIZAR ATENDIMENTO COM TODOS OS DADOS
    @PostMapping("/publico/{token}/finalizar")
    public ResponseEntity<Map<String, Object>> finalizarAtendimento(
            @PathVariable String token,
            @Valid @RequestBody FinalizarAtendimentoRequest request) {

        Contrato contrato = contratoService.finalizarAtendimento(
                token,
                request
        );

        Map<String, Object> resposta = Map.of(
                "linkAssinatura",
                contrato.getLinkAssinatura() != null
                        ? contrato.getLinkAssinatura()
                        : "",
                "statusAssinatura",
                contrato.getStatusAssinatura() != null
                        ? contrato.getStatusAssinatura()
                        : "ERRO_ENVIO"
        );

        return ResponseEntity.ok(resposta);
    }

    // GERAR PDF E ENVIAR PARA AUTENTIQUE
    @PostMapping("/publico/{token}/pdf")
    public ResponseEntity<Map<String, Object>> gerarPdf(
            @PathVariable String token) {

        Contrato contrato = contratoService.gerarESalvarPdf(token);

        Map<String, Object> resposta = Map.of(
                "linkAssinatura",
                contrato.getLinkAssinatura() != null
                        ? contrato.getLinkAssinatura()
                        : "",
                "statusAssinatura",
                contrato.getStatusAssinatura() != null
                        ? contrato.getStatusAssinatura()
                        : "ERRO_ENVIO"
        );

        return ResponseEntity.ok(resposta);
    }

    // VISUALIZAR PDF ORIGINAL PELO TOKEN PÚBLICO
    @GetMapping(
            value = "/publico/{token}/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> visualizarPdf(
            @PathVariable String token) {

        Contrato contrato = contratoService.buscarPorToken(token);

        byte[] arquivoPdf = contrato.getArquivoPdf();

        if (arquivoPdf == null || arquivoPdf.length == 0) {
            return ResponseEntity.notFound().build();
        }

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_PDF);

        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename("contrato-" + contrato.getId() + ".pdf")
                        .build()
        );

        headers.setCacheControl(CacheControl.noStore());

        return new ResponseEntity<>(
                arquivoPdf,
                headers,
                HttpStatus.OK
        );
    }

    // SINCRONIZAR ASSINATURA COM AUTENTIQUE
    @PostMapping("/{id}/sincronizar-assinatura")
    public ResponseEntity<Map<String, Object>> sincronizarAssinatura(
            @PathVariable Long id) {

        Contrato contrato = contratoService.sincronizarAssinatura(id);

        Map<String, Object> resposta = Map.of(
                "contratoId", contrato.getId(),
                "statusAssinatura", contrato.getStatusAssinatura()
        );

        return ResponseEntity.ok(resposta);
    }

    // BAIXAR PDF ASSINADO
    @GetMapping("/{contratoId}/pdf-assinado")
    public ResponseEntity<byte[]> baixarPdfAssinado(
            @PathVariable Long contratoId) {

        byte[] pdf = contratoService.buscarPdfAssinado(contratoId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=contrato-assinado-" + contratoId + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .cacheControl(CacheControl.noStore())
                .body(pdf);
    }
}