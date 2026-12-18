package com.contrato.clinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "contrato")
@NoArgsConstructor
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = true)
    private Cliente cliente;

    @Column(name = "nome_cliente", length = 150)
    private String nomeCliente;

    @Column(name = "telefone_cliente", length = 20)
    private String telefoneCliente;

    @Column(name = "token", unique = true, length = 64)
    private String token;

    @Column(name = "status", length = 30)
    private String status = "AGUARDANDO_PREENCHIMENTO";

    @Column(name = "data_criacao", insertable = false, updatable = false)
    private LocalDateTime dataCriacao;

    // PDF ORIGINAL
    @Column(name = "arquivo_pdf", columnDefinition = "LONGBLOB")
    private byte[] arquivoPdf;

    // PDF ASSINADO
    @Column(name = "arquivo_pdf_assinado", columnDefinition = "LONGBLOB")
    private byte[] arquivoPdfAssinado;

    @Column(name = "autentique_documento_id", length = 100)
    private String autentiqueDocumentoId;

    @Column(name = "link_assinatura", length = 500)
    private String linkAssinatura;

    @Column(name = "status_assinatura", length = 30)
    private String statusAssinatura = "AGUARDANDO_ENVIO";

    @Column(name = "valor", precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "tratamento_medico", columnDefinition = "TEXT")
    private String tratamentoMedico;

    @Column(name = "medicamentos", length = 10)
    private String medicamentos;

    @Column(name = "medicamentos_quais", columnDefinition = "TEXT")
    private String medicamentosQuais;

    @Column(name = "doente_ou_hospitalizado", columnDefinition = "TEXT")
    private String doenteOuHospitalizado;

    @Column(name = "convulsoes", columnDefinition = "TEXT")
    private String convulsoes;

    @Column(name = "problemas_sanguineos", columnDefinition = "TEXT")
    private String problemasSanguineos;

    @Column(name = "problemas_anestesia", columnDefinition = "TEXT")
    private String problemasAnestesia;

    @Column(name = "trauma_face", columnDefinition = "TEXT")
    private String traumaFace;

    @Column(name = "gravida", length = 20)
    private String gravida;

    @Column(name = "febre_reumatica", columnDefinition = "TEXT")
    private String febreReumatica;

    @Column(name = "problemas_cardiacos", columnDefinition = "TEXT")
    private String problemasCardiacos;

    @Column(name = "problemas_renais", columnDefinition = "TEXT")
    private String problemasRenais;

    @Column(name = "problemas_gastricos", columnDefinition = "TEXT")
    private String problemasGastricos;

    @Column(name = "problemas_respiratorios", columnDefinition = "TEXT")
    private String problemasRespiratorios;

    @Column(name = "diabetes", length = 10)
    private String diabetes;

    @Column(name = "aids", length = 10)
    private String aids;

    @Column(name = "hipertensao", length = 10)
    private String hipertensao;

    @Column(name = "outras_doencas", columnDefinition = "TEXT")
    private String outrasDoencas;

    @Column(name = "autorizacao_imagem", length = 10)
    private String autorizacaoImagem;
}
