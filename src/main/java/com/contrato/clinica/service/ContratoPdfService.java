
package com.contrato.clinica.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.contrato.clinica.model.Cliente;
import com.contrato.clinica.model.Contrato;

@Service
public class ContratoPdfService {

    private static final Locale LOCALE = Locale.forLanguageTag("pt-BR");

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] gerarPdf(Contrato contrato) throws IOException {

        if (contrato == null) {
            throw new IllegalArgumentException("Contrato não informado.");
        }

        Cliente cliente = contrato.getCliente();

        if (cliente == null) {
            throw new IllegalStateException(
                "Este contrato ainda não possui um paciente cadastrado."
            );
        }

        try (
            PDDocument documento = new PDDocument();
            ByteArrayOutputStream saida = new ByteArrayOutputStream()
        ) {

            EscritorPdf pdf = new EscritorPdf(documento);

            adicionarCabecalho(pdf);

            adicionarDadosPessoais(pdf, cliente);

            adicionarHistoricoSaude(pdf, contrato);

            adicionarContratoPrestacao(pdf, contrato, cliente);

            adicionarCartaInformacao(pdf);

            adicionarTermoConsentimento(pdf, cliente);

            adicionarAutorizacaoImagem(pdf, contrato, cliente);

            adicionarInstrucoesPosProcedimento(pdf, cliente);

            pdf.fecharPagina();

            documento.save(saida);

            return saida.toByteArray();
        }
    }

    // =========================================================
    // CABEÇALHO
    // =========================================================

    private void adicionarCabecalho(EscritorPdf pdf) throws IOException {

        pdf.adicionarTitulo("DRA. FABIANE CINTRA", 20);

        pdf.adicionarSubtitulo("ODONTOLOGIA ESTÉTICA");

        pdf.adicionarEspaco(20);
    }

    // =========================================================
    // DADOS PESSOAIS
    // =========================================================

    private void adicionarDadosPessoais(
        EscritorPdf pdf,
        Cliente cliente
    ) throws IOException {

        pdf.adicionarTitulo("DADOS PESSOAIS DO PACIENTE", 15);

        pdf.adicionarParagrafo("Nome: " + texto(cliente.getNome()));
        pdf.adicionarParagrafo("CPF: " + texto(cliente.getCpf()));
        pdf.adicionarParagrafo("RG: " + texto(cliente.getRg()));
        pdf.adicionarParagrafo("Telefone: " + texto(cliente.getTelefone()));
        pdf.adicionarParagrafo("E-mail: " + texto(cliente.getEmail()));
        pdf.adicionarParagrafo("CEP: " + texto(cliente.getCep()));
        pdf.adicionarParagrafo("Estado: " + texto(cliente.getEstado()));
        pdf.adicionarParagrafo("Cidade: " + texto(cliente.getCidade()));
        pdf.adicionarParagrafo("Bairro: " + texto(cliente.getBairro()));
        pdf.adicionarParagrafo("Logradouro: " + texto(cliente.getLogradouro()));
        pdf.adicionarParagrafo("Número: " + texto(cliente.getNumero()));
        pdf.adicionarParagrafo("Complemento: " + texto(cliente.getComplemento()));

        pdf.adicionarEspaco(20);
    }

    // =========================================================
    // HISTÓRICO DE SAÚDE
    // =========================================================

    private void adicionarHistoricoSaude(
        EscritorPdf pdf,
        Contrato contrato
    ) throws IOException {

        pdf.adicionarTitulo("HISTÓRICO DE SAÚDE", 16);

        pdf.adicionarTitulo("1. INFORMAÇÕES MÉDICAS", 12);

        pdf.adicionarParagrafo(
            "Está em tratamento médico: " +
            texto(contrato.getTratamentoMedico())
        );

        pdf.adicionarParagrafo(
            "Faz uso de medicamentos: " +
            texto(contrato.getMedicamentos())
        );

        pdf.adicionarParagrafo(
            "Quais medicamentos: " +
            texto(contrato.getMedicamentosQuais())
        );

        pdf.adicionarParagrafo(
            "Esteve doente ou hospitalizado: " +
            texto(contrato.getDoenteOuHospitalizado())
        );

        pdf.adicionarParagrafo(
            "Possui histórico de convulsões: " +
            texto(contrato.getConvulsoes())
        );

        pdf.adicionarEspaco(12);

        pdf.adicionarTitulo("2. CONDIÇÕES DE SAÚDE", 12);

        pdf.adicionarParagrafo(
            "Problemas sanguíneos: " +
            texto(contrato.getProblemasSanguineos())
        );

        pdf.adicionarParagrafo(
            "Problemas com anestesia: " +
            texto(contrato.getProblemasAnestesia())
        );

        pdf.adicionarParagrafo(
            "Febre reumática: " +
            texto(contrato.getFebreReumatica())
        );

        pdf.adicionarParagrafo(
            "Problemas cardíacos: " +
            texto(contrato.getProblemasCardiacos())
        );

        pdf.adicionarParagrafo(
            "Problemas renais: " +
            texto(contrato.getProblemasRenais())
        );

        pdf.adicionarParagrafo(
            "Problemas gástricos: " +
            texto(contrato.getProblemasGastricos())
        );

        pdf.adicionarParagrafo(
            "Problemas respiratórios: " +
            texto(contrato.getProblemasRespiratorios())
        );

        pdf.adicionarParagrafo(
            "Diabetes: " +
            texto(contrato.getDiabetes())
        );

        pdf.adicionarParagrafo(
            "AIDS: " +
            texto(contrato.getAids())
        );

        pdf.adicionarParagrafo(
            "Hipertensão: " +
            texto(contrato.getHipertensao())
        );

        pdf.adicionarEspaco(12);

        pdf.adicionarTitulo("3. INFORMAÇÕES ADICIONAIS", 12);

        pdf.adicionarParagrafo(
            "Trauma na face: " +
            texto(contrato.getTraumaFace())
        );

        pdf.adicionarParagrafo(
            "Gravidez: " +
            texto(contrato.getGravida())
        );

        pdf.adicionarParagrafo(
            "Outras doenças: " +
            texto(contrato.getOutrasDoencas())
        );

        pdf.adicionarEspaco(20);
    }

    // =========================================================
    // DOCUMENTO 1: CONTRATO DE PRESTAÇÃO DE SERVIÇOS
    // =========================================================

    private void adicionarContratoPrestacao(
        EscritorPdf pdf,
        Contrato contrato,
        Cliente cliente
    ) throws IOException {

        pdf.novaPagina();

        pdf.adicionarTitulo(
            "CONTRATO DE PRESTAÇÃO DE SERVIÇOS ODONTOLÓGICOS",
            16
        );

        pdf.adicionarSubtitulo(
            "CONTRATO DENTAL EM RESINA COMPOSTA"
        );

        pdf.adicionarEspaco(15);

        pdf.adicionarParagrafo(
            "Pelo presente instrumento particular de contrato de prestação " +
            "de serviços odontológicos, os contratantes, de um lado " +
            "Dra. FABIANE ALMEIDA CINTRA FREIRE, inscrita no CRO/DF sob " +
            "o nº 9980, portadora do RG nº 3380524 SESP/DF, com consultório " +
            "situado na QI-23, Bloco B, sala 105, Edifício TOP 23, Lago Sul-DF, " +
            "adiante denominada CIRURGIÃ-DENTISTA; e de outro lado, " +
            "o(a) contratante:"
        );

        adicionarIdentificacaoPaciente(pdf, cliente);

        pdf.adicionarParagrafo(
            "Doravante denominado(a) PACIENTE, têm entre si ajustado " +
            "e acordado, na melhor forma do direito, o que segue."
        );

        pdf.adicionarTitulo("OBJETO", 13);

        pdf.adicionarParagrafo(
            "CLÁUSULA PRIMEIRA: Este contrato tem como objeto a prestação " +
            "de serviços odontológicos (na área de Dentística), especificamente " +
            "o procedimento com lentes de contato dental em resina composta, " +
            "executado pela CIRURGIÃ-DENTISTA FABIANE ALMEIDA CINTRA FREIRE; " +
            "com previsão de custos discriminada e autorização expressa para " +
            "realizar o tratamento, que passam a integrar este contrato, " +
            "conforme Consentimento Esclarecido anexo."
        );

        pdf.adicionarTitulo(
            "PREÇO E PAGAMENTO DOS HONORÁRIOS",
            13
        );

        pdf.adicionarParagrafo(
            "CLÁUSULA SEGUNDA: O valor total dos honorários profissionais " +
            "relativos aos serviços odontológicos prestados é de " +
            formatarValor(contrato.getValor()) +
            ", representando a parte autorizada do tratamento."
        );

        pdf.adicionarParagrafo(
            "§ 1º: O valor dos honorários, agora estipulado, poderá ser " +
            "modificado mediante autorização prévia do(a) PACIENTE em caso " +
            "de alteração do plano de tratamento."
        );

        pdf.adicionarParagrafo(
            "§ 2º: O plano de tratamento poderá sofrer alterações nos casos " +
            "em que a própria ciência não tenha alcance para solucionar " +
            "ou por qualquer motivo que inviabilize a sua execução."
        );

        pdf.adicionarParagrafo(
            "§ 2º: Será considerado abandono ao tratamento quando o(a) " +
            "PACIENTE não comparecer às sessões, nos casos em que se exigir " +
            "duas ou mais sessões, e não comunicar ou justificar à " +
            "CIRURGIÃ-DENTISTA a falta no prazo máximo de 5 (cinco) dias."
        );

        pdf.adicionarParagrafo(
            "§ 3º: Ocorrendo a rescisão contratual por qualquer uma das partes, " +
            "os honorários ficarão estabelecidos da seguinte maneira:"
        );

        pdf.adicionarParagrafo(
            "I - Caso ocorra a rescisão por parte do(a) PACIENTE, apenas " +
            "os tratamentos concluídos serão cobrados."
        );

        pdf.adicionarParagrafo(
            "II - Caso ocorra a rescisão por iniciativa da CIRURGIÃ-DENTISTA, " +
            "apenas os tratamentos concluídos serão cobrados."
        );

        pdf.adicionarParagrafo(
            "III - Em qualquer caso de rescisão, a CIRURGIÃ-DENTISTA " +
            "providenciará um relatório sobre a condição atual do paciente, " +
            "de maneira a realizar o ajuste financeiro, com pagamento ou " +
            "devolução do dinheiro, somente após o qual se considerará " +
            "rescindido o presente contrato."
        );

        pdf.adicionarParagrafo(
            "§ 4º: O não cumprimento de qualquer das obrigações constantes " +
            "deste contrato implicará, a critério da parte inocente, na " +
            "rescisão contratual, obrigando-se a parte infratora ao pagamento " +
            "da multa penal, convencionada em 30% (trinta por cento) do valor " +
            "total dos honorários, além de ficar responsável por despesas " +
            "comprovadamente pagas ou assumidas pela parte sem culpa, desde " +
            "que ocasionadas por esta negociação. E, ainda, as custas " +
            "relativas a procedimentos legais e honorários advocatícios."
        );

        pdf.adicionarParagrafo(
            "§ 5º: O pagamento da penalidade prevista no parágrafo anterior " +
            "deverá acontecer no prazo máximo de 30 (trinta) dias, contados " +
            "a partir da rescisão contratual e notificação da parte."
        );

        pdf.adicionarTitulo("GARANTIAS", 13);

        pdf.adicionarParagrafo(
            "CLÁUSULA SEXTA: O(A) PACIENTE declara que foi devidamente " +
            "informado(a) sobre os propósitos, riscos e alternativas de " +
            "tratamento, bem como que a Odontologia não é uma ciência exata " +
            "e que o prognóstico razoavelmente esperado, a partir do " +
            "diagnóstico, poderá não se concretizar diante da resposta " +
            "biológica do(a) PACIENTE e da própria limitação da ciência."
        );

        pdf.adicionarParagrafo(
            "§ 1º: São garantidas ao(à) PACIENTE a qualidade do serviço " +
            "prestado e a assistência enquanto estiver com as lentes de " +
            "contato. O(A) PACIENTE declara estar ciente de que a assistência " +
            "e a manutenção não estão incluídas no preço dos honorários " +
            "deste contrato, devendo pagar a quantia determinada pela " +
            "CIRURGIÃ-DENTISTA no momento oportuno."
        );

        pdf.adicionarParagrafo(
            "§ 2º: O(A) PACIENTE declara estar ciente de que não possui " +
            "garantia de fratura (quebra) nem de alteração de cor, já que " +
            "depende do seu cuidado pessoal."
        );

        pdf.adicionarParagrafo(
            "§ 3º: O(A) PACIENTE deverá realizar a manutenção de 6 (seis) " +
            "em 6 (seis) meses ou no máximo 12 (doze) meses. Se não fizer " +
            "neste período, a CIRURGIÃ-DENTISTA não se responsabilizará " +
            "por eventuais danos causados exclusivamente pela negligência " +
            "(falta de cuidado) do(a) PACIENTE."
        );

        pdf.adicionarTitulo("PRONTUÁRIO DO PACIENTE", 13);

        pdf.adicionarParagrafo(
            "CLÁUSULA DÉCIMA: A CIRURGIÃ-DENTISTA tem o dever de elaborar " +
            "e manter atualizado o prontuário do(a) PACIENTE, sendo garantido " +
            "seu acesso sempre que for solicitado, podendo receber o original " +
            "do documento, mediante recibo discriminado de entrega."
        );

        pdf.adicionarParagrafo(
            "Parágrafo Único: Caso o(a) PACIENTE solicite sua documentação " +
            "radiográfica e demais exames, a CIRURGIÃ-DENTISTA se compromete " +
            "a lhe entregar os documentos originais, após sua duplicação " +
            "para arquivo do consultório. Caso a CIRURGIÃ-DENTISTA tenha " +
            "pagado pelos exames, o(a) paciente deverá pagar o preço " +
            "da duplicação."
        );

        pdf.adicionarTitulo("FORO", 13);

        pdf.adicionarParagrafo(
            "CLÁUSULA DÉCIMA PRIMEIRA: As partes elegem o foro da Comarca " +
            "de Goiânia/GO para dirimir qualquer controvérsia decorrente " +
            "deste contrato."
        );

        pdf.adicionarParagrafo(
            "E, por estarem justas, cientes e de acordo com todas as cláusulas " +
            "e condições, as partes assinam este instrumento em 02 (duas) " +
            "vias de igual teor, na presença de duas testemunhas, para que " +
            "produza todos os efeitos legais."
        );

        adicionarDataDocumento(pdf);

        adicionarAssinaturas(pdf, cliente);

        pdf.adicionarParagrafo(
            "1. Testemunha: __________________________________________"
        );

        pdf.adicionarParagrafo(
            "CPF: ___________________________________________________"
        );

        pdf.adicionarParagrafo(
            "2. Testemunha: __________________________________________"
        );

        pdf.adicionarParagrafo(
            "CPF: ___________________________________________________"
        );
    }

    private void adicionarIdentificacaoPaciente(
        EscritorPdf pdf,
        Cliente cliente
    ) throws IOException {

        pdf.adicionarParagrafo(
            "Nome: " + texto(cliente.getNome())
        );

        pdf.adicionarParagrafo(
            "RG: " + texto(cliente.getRg())
        );

        pdf.adicionarParagrafo(
            "CPF: " + texto(cliente.getCpf())
        );

        pdf.adicionarParagrafo(
            "Endereço: " + endereco(cliente)
        );

        pdf.adicionarParagrafo(
            "Bairro: " + texto(cliente.getBairro())
        );

        pdf.adicionarParagrafo(
            "Cidade: " + texto(cliente.getCidade())
        );

        pdf.adicionarParagrafo(
            "Estado: " + texto(cliente.getEstado())
        );
    }

    // =========================================================
    // DOCUMENTO 2: CARTA DE INFORMAÇÃO
    // =========================================================

    private void adicionarCartaInformacao(
        EscritorPdf pdf
    ) throws IOException {

        pdf.novaPagina();

        pdf.adicionarTitulo("CARTA DE INFORMAÇÃO AO PACIENTE", 17);

        pdf.adicionarSubtitulo(
            "LENTES DE CONTATO EM RESINA COMPOSTA"
        );

        pdf.adicionarParagrafo(
            "Prezado(a) paciente, esta carta tem como objetivo apresentar " +
            "informações importantes sobre o procedimento de lentes de " +
            "contato em resina composta, seus cuidados, limitações e manutenção."
        );

        pdf.adicionarTitulo("1. SOBRE O PROCEDIMENTO", 13);

        pdf.adicionarParagrafo(
            "As lentes de contato em resina composta são laminados estéticos " +
            "confeccionados diretamente sobre a superfície visível dos dentes, " +
            "com a finalidade de modificar sua aparência. Elas não recobrem, " +
            "necessariamente, as superfícies linguais e oclusais."
        );

        pdf.adicionarParagrafo(
            "O procedimento geralmente é realizado em uma única sessão, " +
            "por meio da escultura individual de cada dente."
        );

        pdf.adicionarParagrafo(
            "O tratamento pode ser indicado para alterações de cor, formato, " +
            "alinhamento e tamanho dos dentes, bem como para fechamento de " +
            "espaços entre eles, conhecidos como diastemas."
        );

        pdf.adicionarParagrafo(
            "A indicação depende de avaliação individual. A presença de " +
            "higiene bucal inadequada pode contraindicar a realização " +
            "do procedimento."
        );

        pdf.adicionarTitulo("2. DESGASTE DENTÁRIO", 13);

        pdf.adicionarParagrafo(
            "Na maioria dos casos, o procedimento pode ser realizado sem " +
            "desgaste significativo da estrutura dental. Entretanto, em " +
            "situações específicas, como dentes escurecidos após tratamento " +
            "de canal ou dentes com desalinhamento, podem ser necessários " +
            "pequenos ajustes para alcançar o resultado planejado."
        );

        pdf.adicionarParagrafo(
            "Quando necessário, a profissional explicará previamente " +
            "os ajustes indicados para o caso."
        );

        pdf.adicionarTitulo(
            "3. RESPONSABILIDADES DA CIRURGIÃ-DENTISTA",
            13
        );

        pdf.adicionarParagrafo("A profissional compromete-se a:");

        pdf.adicionarLista(
            "Avaliar corretamente a indicação do procedimento;",
            "Seguir os protocolos clínicos adequados;",
            "Explicar os resultados esperados e as limitações do tratamento;",
            "Orientar sobre vantagens, desvantagens e cuidados necessários;",
            "Fornecer orientações relacionadas à saúde bucal e à manutenção."
        );

        pdf.adicionarTitulo(
            "4. RESPONSABILIDADES DO(A) PACIENTE",
            13
        );

        pdf.adicionarParagrafo("O(a) paciente deverá:");

        pdf.adicionarLista(
            "Seguir as orientações fornecidas pela profissional;",
            "Comunicar qualquer desconforto ou alteração percebida;",
            "Informar sobre bruxismo, doenças periodontais e hábitos alimentares;",
            "Evitar morder tampas de caneta, unhas, caroços de pipoca e objetos duros;",
            "Não utilizar os dentes para abrir embalagens ou garrafas;",
            "Evitar rasgar alimentos utilizando os dentes anteriores."
        );

        pdf.adicionarTitulo("5. HIGIENE BUCAL", 13);

        pdf.adicionarParagrafo(
            "Para preservar a saúde bucal e contribuir para a conservação " +
            "das restaurações, recomenda-se:"
        );

        pdf.adicionarLista(
            "Utilizar fio dental após as refeições;",
            "Realizar escovação dentária três vezes ao dia;",
            "Manter os cuidados de higiene orientados pela profissional."
        );

        pdf.adicionarParagrafo(
            "A ausência de uso do fio dental pode favorecer o acúmulo de " +
            "resíduos entre os dentes, inflamação gengival e alterações " +
            "estéticas na região."
        );

        pdf.adicionarTitulo(
            "6. CUIDADOS COM A ALIMENTAÇÃO NOS PRIMEIROS DIAS",
            13
        );

        pdf.adicionarParagrafo(
            "Nos primeiros três dias após o procedimento, recomenda-se " +
            "evitar alimentos e bebidas com pigmentação intensa, como:"
        );

        pdf.adicionarLista(
            "Café;",
            "Refrigerantes escuros, como Coca-Cola;",
            "Açaí;",
            "Cúrcuma;",
            "Vinho;",
            "Suco de uva;",
            "Outros alimentos com pigmentos intensos."
        );

        pdf.adicionarParagrafo(
            "Esse cuidado é recomendado durante o período inicial de " +
            "estabilização da cor da resina composta."
        );

        pdf.adicionarTitulo("7. MANUTENÇÃO", 13);

        pdf.adicionarParagrafo(
            "A manutenção periódica é importante para acompanhar as condições " +
            "das restaurações e realizar os cuidados necessários."
        );

        pdf.adicionarLista(
            "Pacientes não fumantes: manutenção a cada 6 meses;",
            "Pacientes fumantes: manutenção a cada 4 meses."
        );

        pdf.adicionarParagrafo(
            "O valor informado para a manutenção é de R$ 350,00, podendo " +
            "sofrer alterações sem aviso prévio."
        );

        pdf.adicionarTitulo("8. GARANTIA E REPAROS", 13);

        pdf.adicionarParagrafo(
            "A clínica oferece o prazo de um mês de garantia para ajustes " +
            "e intercorrências relacionadas à quebra das restaurações, " +
            "prestando assistência ao(à) paciente."
        );

        pdf.adicionarParagrafo(
            "A garantia não contempla danos decorrentes de força excessiva, " +
            "hábitos inadequados ou utilização dos dentes para atividades " +
            "diferentes de sua função natural."
        );

        pdf.adicionarParagrafo(
            "Após o prazo de garantia, o valor informado para reparo é de " +
            "R$ 250,00 por lente, podendo sofrer alterações sem aviso prévio."
        );

        pdf.adicionarTitulo("9. COLORAÇÃO E RESULTADO ESTÉTICO", 13);

        pdf.adicionarParagrafo(
            "A manutenção periódica não tem como finalidade alterar a cor " +
            "das lentes ou realizar o clareamento dos dentes. A conservação " +
            "da aparência depende também dos hábitos alimentares e da " +
            "higiene bucal."
        );

        pdf.adicionarParagrafo(
            "A adoção dos cuidados recomendados contribui para preservar " +
            "a aparência das restaurações ao longo do tempo."
        );

        pdf.adicionarEspaco(15);

        pdf.adicionarParagrafo(
            "Em caso de dúvidas, procure a profissional responsável pelo " +
            "seu tratamento para receber orientações."
        );

        pdf.adicionarParagrafo(
            "Dra. Fabiane Almeida Cintra Freire"
        );

        pdf.adicionarParagrafo("CRO/DF nº 9980");
    }

    // =========================================================
    // DOCUMENTO 3: TERMO DE CONSENTIMENTO
    // =========================================================

    private void adicionarTermoConsentimento(
        EscritorPdf pdf,
        Cliente cliente
    ) throws IOException {

        pdf.novaPagina();

        pdf.adicionarTitulo("TERMO DE CONSENTIMENTO", 17);

        pdf.adicionarSubtitulo(
            "LENTES DE CONTATO DENTAL EM RESINA COMPOSTA"
        );

        pdf.adicionarParagrafo(
            "Pelo presente termo, o(a) paciente identificado(a) abaixo " +
            "declara estar ciente das informações apresentadas e manifesta " +
            "seu consentimento para a realização do tratamento odontológico " +
            "com lentes de contato dental em resina composta."
        );

        pdf.adicionarParagrafo(
            "Nome completo: " + texto(cliente.getNome())
        );

        pdf.adicionarParagrafo(
            "RG: " + texto(cliente.getRg())
        );

        pdf.adicionarParagrafo(
            "CPF: " + texto(cliente.getCpf())
        );

        pdf.adicionarTitulo("1. CIÊNCIA SOBRE O TRATAMENTO", 13);

        pdf.adicionarParagrafo(
            "Declaro que recebi as informações necessárias sobre o tratamento " +
            "com lentes de contato dental em resina composta, incluindo suas " +
            "características, possibilidades estéticas, limitações e cuidados " +
            "necessários."
        );

        pdf.adicionarParagrafo(
            "Declaro também que tive a oportunidade de esclarecer minhas " +
            "dúvidas com a CIRURGIÃ-DENTISTA antes da realização do procedimento."
        );

        pdf.adicionarTitulo("2. ESCOLHA DA COR", 13);

        pdf.adicionarParagrafo(
            "Declaro estar ciente de que a escolha da cor das lentes de " +
            "contato dental é realizada por mim, paciente, durante as " +
            "consultas e com a orientação da profissional."
        );

        pdf.adicionarParagrafo(
            "Reconheço que a escolha da cor faz parte das decisões estéticas " +
            "do tratamento e que devo manifestar minha preferência antes " +
            "da execução do procedimento."
        );

        pdf.adicionarTitulo("3. ALTERAÇÕES APÓS A EXECUÇÃO", 13);

        pdf.adicionarParagrafo(
            "Estou ciente de que, após a escolha da cor e a execução do " +
            "procedimento, qualquer solicitação de alteração poderá exigir " +
            "a realização de um novo procedimento, com custos adicionais."
        );

        pdf.adicionarParagrafo(
            "Dessa forma, comprometo-me a avaliar e confirmar minhas escolhas " +
            "antes da execução do tratamento."
        );

        pdf.adicionarTitulo("4. DECLARAÇÃO DE CONSENTIMENTO", 13);

        pdf.adicionarParagrafo(
            "Declaro que li e compreendi as informações deste termo, que tive " +
            "a oportunidade de esclarecer minhas dúvidas e que estou de " +
            "acordo com as condições aqui apresentadas."
        );

        pdf.adicionarParagrafo(
            "Manifesto, de forma livre e consciente, meu consentimento para " +
            "a realização do tratamento proposto, conforme planejamento e " +
            "orientações da CIRURGIÃ-DENTISTA."
        );

        adicionarDataDocumento(pdf);

        adicionarAssinaturas(pdf, cliente);
    }

    // =========================================================
    // DOCUMENTO 4: AUTORIZAÇÃO DE USO DE IMAGEM
    // =========================================================

    private void adicionarAutorizacaoImagem(
        EscritorPdf pdf,
        Contrato contrato,
        Cliente cliente
    ) throws IOException {

        pdf.novaPagina();

        pdf.adicionarTitulo("AUTORIZAÇÃO DE USO DE IMAGEM", 17);

        pdf.adicionarSubtitulo(
            "CONSENTIMENTO LIVRE E ESCLARECIDO"
        );

        pdf.adicionarParagrafo(
            "Pelo presente instrumento, o(a) paciente identificado(a) abaixo " +
            "declara estar ciente das condições relacionadas à utilização " +
            "de sua imagem e manifesta sua decisão livre e voluntária."
        );

        pdf.adicionarParagrafo(
            "Nome completo: " + texto(cliente.getNome())
        );

        pdf.adicionarParagrafo(
            "RG: " + texto(cliente.getRg())
        );

        pdf.adicionarParagrafo(
            "CPF: " + texto(cliente.getCpf())
        );

        pdf.adicionarTitulo("1. FINALIDADE DA AUTORIZAÇÃO", 13);

        pdf.adicionarParagrafo(
            "Autorizo, de forma gratuita, a utilização de fotografias, vídeos " +
            "e demais registros de imagem realizados durante meu atendimento " +
            "odontológico pela CIRURGIÃ-DENTISTA Dra. Fabiane Almeida Cintra " +
            "Freire, CRO/DF nº 9980."
        );

        pdf.adicionarParagrafo(
            "A utilização poderá ocorrer para as seguintes finalidades:"
        );

        pdf.adicionarLista(
            "Divulgação em materiais impressos e institucionais da clínica;",
            "Publicações em redes sociais e canais digitais profissionais;",
            "Apresentações de trabalhos científicos;",
            "Participação em congressos, cursos e eventos odontológicos;",
            "Apresentação de casos clínicos e divulgação profissional dos resultados dos tratamentos;",
            "Materiais de divulgação institucional e publicitária relacionados à atividade odontológica."
        );

        pdf.adicionarTitulo("2. GRATUIDADE E UTILIZAÇÃO", 13);

        pdf.adicionarParagrafo(
            "A autorização, quando concedida, será gratuita, não gerando " +
            "qualquer pagamento, remuneração ou compensação financeira " +
            "ao(à) paciente."
        );

        pdf.adicionarParagrafo(
            "A utilização poderá envolver diferentes formatos, meios de " +
            "comunicação, publicações e reproduções, respeitadas as finalidades " +
            "informadas neste documento e os limites legais e éticos aplicáveis."
        );

        pdf.adicionarTitulo("3. IDENTIFICAÇÃO E PRIVACIDADE", 13);

        pdf.adicionarParagrafo(
            "Estou ciente de que os registros utilizados poderão representar " +
            "minha condição clínica e os resultados específicos do meu tratamento."
        );

        pdf.adicionarParagrafo(
            "A utilização da imagem deverá respeitar minha dignidade, " +
            "privacidade e os direitos relacionados aos meus dados pessoais, " +
            "observando a legislação aplicável."
        );

        pdf.adicionarParagrafo(
            "A autorização não permite a utilização da minha imagem de maneira " +
            "descontextualizada ou que possa causar constrangimento ou prejuízo " +
            "à minha honra."
        );

        pdf.adicionarTitulo("4. CARÁTER VOLUNTÁRIO", 13);

        pdf.adicionarParagrafo(
            "Declaro estar ciente de que esta autorização é inteiramente opcional."
        );

        pdf.adicionarParagrafo(
            "Minha decisão de autorizar ou não autorizar o uso da imagem não " +
            "interfere na realização do tratamento, na qualidade do atendimento " +
            "ou na relação profissional com a CIRURGIÃ-DENTISTA."
        );

        pdf.adicionarParagrafo(
            "Também estou ciente de que poderei solicitar informações sobre " +
            "a utilização dos registros e exercer os direitos previstos na " +
            "legislação aplicável."
        );

        pdf.adicionarTitulo("5. DECLARAÇÃO FINAL", 13);

        pdf.adicionarParagrafo(
            "Declaro que li e compreendi as informações deste documento, " +
            "que tive a oportunidade de esclarecer minhas dúvidas e que " +
            "minha decisão será manifestada livremente por meio da opção abaixo."
        );

        pdf.adicionarTitulo("MANIFESTAÇÃO DO(A) PACIENTE", 13);

        pdf.adicionarParagrafo(
            "Decisão registrada: " +
            texto(contrato.getAutorizacaoImagem())
        );

        pdf.adicionarParagrafo(
            "SIM = EU AUTORIZO."
        );

        pdf.adicionarParagrafo(
            "NAO = EU NÃO AUTORIZO."
        );

        pdf.adicionarParagrafo(
            "A recusa da autorização de imagem não impede a realização " +
            "do tratamento odontológico."
        );

        adicionarDataDocumento(pdf);

        adicionarAssinaturas(pdf, cliente);
    }

    // =========================================================
    // DOCUMENTO 5: INSTRUÇÕES PÓS-PROCEDIMENTO
    // =========================================================

    private void adicionarInstrucoesPosProcedimento(
        EscritorPdf pdf,
        Cliente cliente
    ) throws IOException {

        pdf.novaPagina();

        pdf.adicionarTitulo(
            "INSTRUÇÕES E CUIDADOS APÓS A REALIZAÇÃO DAS LENTES DE CONTATO EM RESINA",
            16
        );

        pdf.adicionarSubtitulo(
            "DRA. FABIANE CINTRA — ODONTOLOGIA ESTÉTICA"
        );

        pdf.adicionarParagrafo(
            "Para preservar a estética, a qualidade e a durabilidade das " +
            "suas lentes de contato em resina composta, é fundamental seguir " +
            "as orientações abaixo."
        );

        pdf.adicionarTitulo("1. CUIDADOS COM A ALIMENTAÇÃO", 13);

        pdf.adicionarParagrafo(
            "Nos primeiros 3 (três) dias após o procedimento, recomendamos " +
            "evitar alimentos e bebidas com pigmentação intensa, pois a " +
            "resina passa por um processo de estabilização da cor."
        );

        pdf.adicionarParagrafo("Evite, principalmente:");

        pdf.adicionarLista(
            "Café;",
            "Refrigerantes escuros, como Coca-Cola;",
            "Açaí;",
            "Vinho tinto;",
            "Suco de uva;",
            "Alimentos com cúrcuma e outros pigmentos fortes."
        );

        pdf.adicionarTitulo("2. HIGIENE BUCAL", 13);

        pdf.adicionarParagrafo(
            "A higiene bucal adequada é indispensável para a conservação " +
            "das lentes e para a saúde dos dentes e gengivas."
        );

        pdf.adicionarLista(
            "Escove os dentes pelo menos 3 (três) vezes ao dia;",
            "Utilize fio dental após as refeições;",
            "Mantenha acompanhamento odontológico periódico;",
            "Evite acumular resíduos alimentares entre os dentes."
        );

        pdf.adicionarParagrafo(
            "A ausência de higiene adequada, especialmente do uso do fio " +
            "dental, pode favorecer inflamações gengivais, acúmulo de resíduos " +
            "e alterações na aparência dos dentes."
        );

        pdf.adicionarTitulo("3. CUIDADOS PARA EVITAR FRATURAS", 13);

        pdf.adicionarParagrafo(
            "As lentes de resina exigem alguns cuidados durante a alimentação " +
            "e nas atividades do dia a dia. Evite utilizar os dentes para:"
        );

        pdf.adicionarLista(
            "Roer unhas;",
            "Morder canetas ou objetos rígidos;",
            "Abrir embalagens;",
            "Abrir garrafas;",
            "Morder balas muito duras ou alimentos rígidos;",
            "Morder diretamente alimentos muito resistentes com os dentes da frente."
        );

        pdf.adicionarParagrafo(
            "Ao consumir alimentos mais duros, procure utilizar os dentes " +
            "posteriores, respeitando sempre os limites de sua mastigação."
        );

        pdf.adicionarTitulo("4. MANUTENÇÃO PERIÓDICA", 13);

        pdf.adicionarParagrafo(
            "A manutenção profissional é importante para preservar o acabamento, " +
            "o brilho e a qualidade estética das lentes de resina."
        );

        pdf.adicionarParagrafo(
            "Recomendamos os seguintes intervalos:"
        );

        pdf.adicionarLista(
            "Pacientes não fumantes: manutenção a cada 6 (seis) meses.",
            "Pacientes fumantes: manutenção a cada 4 (quatro) meses."
        );

        pdf.adicionarParagrafo(
            "O valor informado para a manutenção é de R$ 350,00, podendo " +
            "sofrer alterações sem aviso prévio."
        );

        pdf.adicionarParagrafo(
            "A manutenção tem como objetivo conservar o acabamento e o brilho " +
            "da resina. Ela não tem a finalidade de alterar a cor das lentes " +
            "ou realizar clareamento dental."
        );

        pdf.adicionarTitulo("5. GARANTIA E ASSISTÊNCIA", 13);

        pdf.adicionarParagrafo(
            "A clínica oferece o prazo de garantia de 1 (um) mês para ajustes " +
            "e eventuais quebras, conforme as condições estabelecidas no " +
            "contrato de prestação de serviços."
        );

        pdf.adicionarParagrafo(
            "A garantia não contempla danos decorrentes de utilização " +
            "inadequada, força excessiva ou hábitos prejudiciais à conservação " +
            "das lentes."
        );

        pdf.adicionarParagrafo(
            "Após o período de garantia, o valor informado para reparo é de " +
            "R$ 250,00 por lente, podendo sofrer alterações sem aviso prévio."
        );

        pdf.adicionarTitulo("6. CONSIDERAÇÕES IMPORTANTES", 13);

        pdf.adicionarParagrafo(
            "A durabilidade das lentes depende de diversos fatores, incluindo " +
            "os hábitos do paciente, a higiene bucal, a alimentação e a " +
            "realização das manutenções recomendadas."
        );

        pdf.adicionarParagrafo(
            "O acompanhamento periódico permite avaliar as condições das " +
            "lentes e identificar a necessidade de eventuais ajustes."
        );

        pdf.adicionarParagrafo(
            "Em caso de desconforto, alteração ou fratura, entre em contato " +
            "com a clínica para receber orientação profissional."
        );

        adicionarDataDocumento(pdf);

        adicionarAssinaturas(pdf, cliente);
    }

    // =========================================================
    // ASSINATURAS
    // =========================================================

    private void adicionarAssinaturas(
        EscritorPdf pdf,
        Cliente cliente
    ) throws IOException {

        pdf.adicionarEspaco(20);

        pdf.adicionarTitulo("ASSINATURA ELETRÔNICA", 13);

        pdf.adicionarParagrafo(
            "Este documento será encaminhado para assinatura eletrônica."
        );

        pdf.adicionarParagrafo(
            "A assinatura eletrônica será habilitada após a integração " +
            "da plataforma de assinatura."
        );

        pdf.adicionarEspaco(20);

        pdf.adicionarParagrafo("PACIENTE:");

        pdf.adicionarParagrafo(
            texto(cliente.getNome())
        );

        pdf.adicionarParagrafo(
            "Assinatura eletrônica pendente."
        );

        pdf.adicionarEspaco(15);

        pdf.adicionarParagrafo("CIRURGIÃ-DENTISTA:");

        pdf.adicionarParagrafo(
            "Dra. Fabiane Almeida Cintra Freire"
        );

        pdf.adicionarParagrafo(
            "CRO/DF nº 9980"
        );

        pdf.adicionarParagrafo(
            "Assinatura eletrônica pendente."
        );
    }

    // =========================================================
    // DATA
    // =========================================================

    private void adicionarDataDocumento(
        EscritorPdf pdf
    ) throws IOException {

        String data = LocalDate.now(
            ZoneId.of("America/Sao_Paulo")
        ).format(FORMATO_DATA);

        pdf.adicionarEspaco(15);

        pdf.adicionarParagrafo(
            "Brasília, " + data + "."
        );
    }

    // =========================================================
    // FORMATAÇÃO DE VALORES
    // =========================================================

    private String formatarValor(BigDecimal valor) {

        if (valor == null) {
            return "Não informado";
        }

        NumberFormat formato =
            NumberFormat.getCurrencyInstance(LOCALE);

        return formato.format(valor);
    }

    // =========================================================
    // TRATAMENTO DE VALORES
    // =========================================================

    private String texto(String valor) {

        return valor == null || valor.isBlank()
            ? "Não informado"
            : valor.trim();
    }

    private String endereco(Cliente cliente) {

        StringBuilder endereco = new StringBuilder();

        adicionarParteEndereco(endereco, cliente.getLogradouro());
        adicionarParteEndereco(endereco, cliente.getNumero());
        adicionarParteEndereco(endereco, cliente.getComplemento());

        return endereco.isEmpty()
            ? "Não informado"
            : endereco.toString();
    }

    private void adicionarParteEndereco(
        StringBuilder endereco,
        String parte
    ) {

        if (parte != null && !parte.isBlank()) {

            if (!endereco.isEmpty()) {
                endereco.append(", ");
            }

            endereco.append(parte.trim());
        }
    }

    // =========================================================
    // ESCRITOR DO PDF
    // =========================================================

    private static class EscritorPdf {

        private static final float MARGEM = 50;

        private static final float LARGURA_PAGINA =
            PDRectangle.A4.getWidth();

        private static final float ALTURA_PAGINA =
            PDRectangle.A4.getHeight();

        private static final float LIMITE_INFERIOR = 50;

        private final PDDocument documento;

        private PDPage pagina;

        private PDPageContentStream conteudo;

        private PDType0Font fonte;

        private float posicaoY;

        public EscritorPdf(
            PDDocument documento
        ) throws IOException {

            this.documento = documento;

            ClassPathResource recursoFonte =
                new ClassPathResource("fonts/DejaVuSans.ttf");

            try (InputStream arquivoFonte =
                recursoFonte.getInputStream()) {

                this.fonte = PDType0Font.load(
                    documento,
                    arquivoFonte
                );
            }

            criarPagina();
        }

        private void criarPagina() throws IOException {

            pagina = new PDPage(PDRectangle.A4);

            documento.addPage(pagina);

            conteudo = new PDPageContentStream(
                documento,
                pagina
            );

            posicaoY = ALTURA_PAGINA - MARGEM;
        }

        private void fecharPagina() throws IOException {

            if (conteudo != null) {

                conteudo.close();

                conteudo = null;
            }
        }

        private void novaPagina() throws IOException {

            fecharPagina();

            criarPagina();
        }

        private void adicionarTitulo(
            String titulo,
            float tamanho
        ) throws IOException {

            adicionarParagrafoFormatado(
                titulo.toUpperCase(Locale.ROOT),
                tamanho,
                10,
                5
            );
        }

        private void adicionarSubtitulo(
            String subtitulo
        ) throws IOException {

            adicionarParagrafoFormatado(
                subtitulo,
                11,
                5,
                10
            );
        }

        private void adicionarParagrafo(
            String texto
        ) throws IOException {

            adicionarParagrafoFormatado(
                texto,
                10,
                5,
                5
            );
        }

        private void adicionarLista(
            String... itens
        ) throws IOException {

            for (String item : itens) {

                adicionarParagrafo(
                    "- " + item
                );
            }
        }

        private void adicionarParagrafoFormatado(
            String texto,
            float tamanhoFonte,
            float espacamentoLinha,
            float espacamentoParagrafo
        ) throws IOException {

            if (texto == null) {
                return;
            }

            String[] paragrafos = texto.split("\\R", -1);

            for (String paragrafo : paragrafos) {

                if (paragrafo.isBlank()) {

                    posicaoY -= espacamentoParagrafo;

                    continue;
                }

                String[] palavras = paragrafo.trim().split("\\s+");

                StringBuilder linha = new StringBuilder();

                for (String palavra : palavras) {

                    String teste = linha.isEmpty()
                        ? palavra
                        : linha + " " + palavra;

                    float largura =
                        fonte.getStringWidth(teste) / 1000 * tamanhoFonte;

                    float larguraMaxima =
                        LARGURA_PAGINA - (MARGEM * 2);

                    if (
                        largura > larguraMaxima &&
                        !linha.isEmpty()
                    ) {

                        escreverLinha(
                            linha.toString(),
                            tamanhoFonte,
                            espacamentoLinha
                        );

                        linha = new StringBuilder(palavra);

                    } else {

                        if (!linha.isEmpty()) {
                            linha.append(" ");
                        }

                        linha.append(palavra);
                    }
                }

                if (!linha.isEmpty()) {

                    escreverLinha(
                        linha.toString(),
                        tamanhoFonte,
                        espacamentoLinha
                    );
                }

                posicaoY -= espacamentoParagrafo;
            }
        }

        private void escreverLinha(
            String texto,
            float tamanhoFonte,
            float espacamentoLinha
        ) throws IOException {

            if (posicaoY < LIMITE_INFERIOR) {

                fecharPagina();

                criarPagina();
            }

            conteudo.beginText();

            conteudo.setFont(fonte, tamanhoFonte);

            conteudo.newLineAtOffset(
                MARGEM,
                posicaoY
            );

            conteudo.showText(texto);

            conteudo.endText();

            posicaoY -= tamanhoFonte + espacamentoLinha;
        }

        private void adicionarEspaco(
            float espaco
        ) {

            posicaoY -= espaco;
        }
    }
}
