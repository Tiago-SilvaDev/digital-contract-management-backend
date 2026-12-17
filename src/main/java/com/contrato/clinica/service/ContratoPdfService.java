package com.contrato.clinica.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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
            adicionarInstrucoesPosProcedimento(pdf);

            // Assinatura única, somente no final do documento.
            adicionarAssinaturas(pdf, cliente);

            pdf.fecharPagina();

            documento.save(saida);

            return saida.toByteArray();
        }
    }

    // =========================================================
    // CABEÇALHO
    // =========================================================

    private void adicionarCabecalho(EscritorPdf pdf) throws IOException {
        pdf.adicionarLogo();
        pdf.adicionarTituloDocumento("DRA. FABIANE CINTRA", 18);
        pdf.adicionarSubtitulo("ODONTOLOGIA ESTÉTICA");
        pdf.adicionarEspaco(20);
    }

    // =========================================================
    // DADOS PESSOAIS
    // =========================================================

    private void adicionarDadosPessoais(EscritorPdf pdf, Cliente cliente)
            throws IOException {

        pdf.adicionarTitulo("DADOS PESSOAIS DO PACIENTE", 15);

        pdf.adicionarCampos(
            "Nome", texto(cliente.getNome()),
            "CPF", cpf(cliente.getCpf()),
            "RG", texto(cliente.getRg()),
            "Telefone", telefone(cliente.getTelefone()),
            "E-mail", texto(cliente.getEmail()),
            "CEP", cep(cliente.getCep()),
            "Estado", uf(cliente.getEstado()),
            "Cidade", texto(cliente.getCidade()),
            "Bairro", texto(cliente.getBairro()),
            "Logradouro", texto(cliente.getLogradouro()),
            "Número", texto(cliente.getNumero()),
            "Complemento", texto(cliente.getComplemento()));

        pdf.adicionarEspaco(20);
    }

    // =========================================================
    // HISTÓRICO DE SAÚDE
    // =========================================================

    private void adicionarHistoricoSaude(EscritorPdf pdf, Contrato contrato)
            throws IOException {

        pdf.adicionarTitulo("HISTÓRICO DE SAÚDE", 16);
        pdf.adicionarTitulo("1. INFORMAÇÕES MÉDICAS", 12);

        pdf.adicionarCampos(
            "Está em tratamento médico", texto(contrato.getTratamentoMedico()),
            "Faz uso de medicamentos", texto(contrato.getMedicamentos()),
            "Quais medicamentos", texto(contrato.getMedicamentosQuais()),
            "Esteve doente ou hospitalizado", texto(contrato.getDoenteOuHospitalizado()),
            "Possui histórico de convulsões", texto(contrato.getConvulsoes()));

        pdf.adicionarEspaco(12);
        pdf.adicionarTitulo("2. CONDIÇÕES DE SAÚDE", 12);

        pdf.adicionarCampos(
            "Problemas sanguíneos", texto(contrato.getProblemasSanguineos()),
            "Problemas com anestesia", texto(contrato.getProblemasAnestesia()),
            "Febre reumática", texto(contrato.getFebreReumatica()),
            "Problemas cardíacos", texto(contrato.getProblemasCardiacos()),
            "Problemas renais", texto(contrato.getProblemasRenais()),
            "Problemas gástricos", texto(contrato.getProblemasGastricos()),
            "Problemas respiratórios", texto(contrato.getProblemasRespiratorios()),
            "Diabetes", texto(contrato.getDiabetes()),
            "AIDS", texto(contrato.getAids()),
            "Hipertensão", texto(contrato.getHipertensao()));

        pdf.adicionarEspaco(12);
        pdf.adicionarTitulo("3. INFORMAÇÕES ADICIONAIS", 12);

        pdf.adicionarCampos(
            "Trauma na face", texto(contrato.getTraumaFace()),
            "Gravidez", texto(contrato.getGravida()),
            "Outras doenças", texto(contrato.getOutrasDoencas()));

        pdf.adicionarEspaco(20);
    }

    // =========================================================
    // DOCUMENTO 1: CONTRATO DE PRESTAÇÃO DE SERVIÇOS
    // =========================================================

    private void adicionarContratoPrestacao(
            EscritorPdf pdf, Contrato contrato, Cliente cliente)
            throws IOException {

        pdf.iniciarDocumento();

        pdf.adicionarTituloDocumento("CONTRATO DE PRESTAÇÃO DE SERVIÇOS ODONTOLÓGICOS", 14);
        pdf.adicionarSubtitulo("CONTRATO DENTAL EM RESINA COMPOSTA");
        pdf.adicionarEspaco(15);

        pdf.adicionarParagrafo(
            "Pelo presente instrumento particular de contrato de prestação " +
            "de serviços odontológicos, os contratantes, de um lado " +
            "Dra. FABIANE ALMEIDA CINTRA FREIRE, inscrita no CRO/DF sob " +
            "o nº 9980, portadora do RG nº 3380524 SESP/DF, com consultório " +
            "situado na QI-23, Bloco B, sala 105, Edifício TOP 23, Lago Sul-DF, " +
            "adiante denominada CIRURGIÃ-DENTISTA; e de outro lado, " +
            "o(a) contratante:");

        adicionarIdentificacaoPaciente(pdf, cliente);

        pdf.adicionarParagrafo(
            "Doravante denominado(a) PACIENTE, têm entre si ajustado " +
            "e acordado, na melhor forma do direito, o que segue.");

        pdf.adicionarTitulo("OBJETO", 13);
        pdf.adicionarParagrafo(
            "CLÁUSULA PRIMEIRA: Este contrato tem como objeto a prestação " +
            "de serviços odontológicos (na área de Dentística), especificamente " +
            "o procedimento com lentes de contato dental em resina composta, " +
            "executado pela CIRURGIÃ-DENTISTA FABIANE ALMEIDA CINTRA FREIRE; " +
            "com previsão de custos discriminada e autorização expressa para " +
            "realizar o tratamento, que passam a integrar este contrato, " +
            "conforme Consentimento Esclarecido anexo.");

        pdf.adicionarTitulo("PREÇO E PAGAMENTO DOS HONORÁRIOS", 13);
        pdf.adicionarDestaque(
            "CLÁUSULA SEGUNDA: O valor total dos honorários profissionais " +
            "relativos aos serviços odontológicos prestados é de " +
            formatarValor(contrato.getValor()) +
            ", representando a parte autorizada do tratamento.");
        pdf.adicionarParagrafo(
            "§ 1º: O valor dos honorários, agora estipulado, poderá ser " +
            "modificado mediante autorização prévia do(a) PACIENTE em caso " +
            "de alteração do plano de tratamento.");
        pdf.adicionarParagrafo(
            "§ 2º: O plano de tratamento poderá sofrer alterações nos casos " +
            "em que a própria ciência não tenha alcance para solucionar " +
            "ou por qualquer motivo que inviabilize a sua execução.");
        pdf.adicionarParagrafo(
            "§ 2º: Será considerado abandono ao tratamento quando o(a) " +
            "PACIENTE não comparecer às sessões, nos casos em que se exigir " +
            "duas ou mais sessões, e não comunicar ou justificar à " +
            "CIRURGIÃ-DENTISTA a falta no prazo máximo de 5 (cinco) dias.");
        pdf.adicionarParagrafo(
            "§ 3º: Ocorrendo a rescisão contratual por qualquer uma das partes, " +
            "os honorários ficarão estabelecidos da seguinte maneira:");
        pdf.adicionarParagrafo(
            "I - Caso ocorra a rescisão por parte do(a) PACIENTE, apenas " +
            "os tratamentos concluídos serão cobrados.");
        pdf.adicionarParagrafo(
            "II - Caso ocorra a rescisão por iniciativa da CIRURGIÃ-DENTISTA, " +
            "apenas os tratamentos concluídos serão cobrados.");
        pdf.adicionarParagrafo(
            "III - Em qualquer caso de rescisão, a CIRURGIÃ-DENTISTA " +
            "providenciará um relatório sobre a condição atual do paciente, " +
            "de maneira a realizar o ajuste financeiro, com pagamento ou " +
            "devolução do dinheiro, somente após o qual se considerará " +
            "rescindido o presente contrato.");
        pdf.adicionarDestaque(
            "§ 4º: O não cumprimento de qualquer das obrigações constantes " +
            "deste contrato implicará, a critério da parte inocente, na " +
            "rescisão contratual, obrigando-se a parte infratora ao pagamento " +
            "da multa penal, convencionada em 30% (trinta por cento) do valor " +
            "total dos honorários, além de ficar responsável por despesas " +
            "comprovadamente pagas ou assumidas pela parte sem culpa, desde " +
            "que ocasionadas por esta negociação. E, ainda, as custas " +
            "relativas a procedimentos legais e honorários advocatícios.");
        pdf.adicionarParagrafo(
            "§ 5º: O pagamento da penalidade prevista no parágrafo anterior " +
            "deverá acontecer no prazo máximo de 30 (trinta) dias, contados " +
            "a partir da rescisão contratual e notificação da parte.");

        pdf.adicionarTitulo("GARANTIAS", 13);
        pdf.adicionarParagrafo(
            "CLÁUSULA SEXTA: O(A) PACIENTE declara que foi devidamente " +
            "informado(a) sobre os propósitos, riscos e alternativas de " +
            "tratamento, bem como que a Odontologia não é uma ciência exata " +
            "e que o prognóstico razoavelmente esperado, a partir do " +
            "diagnóstico, poderá não se concretizar diante da resposta " +
            "biológica do(a) PACIENTE e da própria limitação da ciência.");
        pdf.adicionarParagrafo(
            "§ 1º: São garantidas ao(à) PACIENTE a qualidade do serviço " +
            "prestado e a assistência enquanto estiver com as lentes de " +
            "contato. O(A) PACIENTE declara estar ciente de que a assistência " +
            "e a manutenção não estão incluídas no preço dos honorários " +
            "deste contrato, devendo pagar a quantia determinada pela " +
            "CIRURGIÃ-DENTISTA no momento oportuno.");
        pdf.adicionarDestaque(
            "§ 2º: O(A) PACIENTE declara estar ciente de que não possui " +
            "garantia de fratura (quebra) nem de alteração de cor, já que " +
            "depende do seu cuidado pessoal.");
        pdf.adicionarParagrafo(
            "§ 3º: O(A) PACIENTE deverá realizar a manutenção de 6 (seis) " +
            "em 6 (seis) meses ou no máximo 12 (doze) meses. Se não fizer " +
            "neste período, a CIRURGIÃ-DENTISTA não se responsabilizará " +
            "por eventuais danos causados exclusivamente pela negligência " +
            "(falta de cuidado) do(a) PACIENTE.");

        pdf.adicionarTitulo("PRONTUÁRIO DO PACIENTE", 13);
        pdf.adicionarParagrafo(
            "CLÁUSULA DÉCIMA: A CIRURGIÃ-DENTISTA tem o dever de elaborar " +
            "e manter atualizado o prontuário do(a) PACIENTE, sendo garantido " +
            "seu acesso sempre que for solicitado, podendo receber o original " +
            "do documento, mediante recibo discriminado de entrega.");
        pdf.adicionarParagrafo(
            "Parágrafo Único: Caso o(a) PACIENTE solicite sua documentação " +
            "radiográfica e demais exames, a CIRURGIÃ-DENTISTA se compromete " +
            "a lhe entregar os documentos originais, após sua duplicação " +
            "para arquivo do consultório. Caso a CIRURGIÃ-DENTISTA tenha " +
            "pagado pelos exames, o(a) paciente deverá pagar o preço " +
            "da duplicação.");

        pdf.adicionarTitulo("FORO", 13);
        pdf.adicionarParagrafo(
            "CLÁUSULA DÉCIMA PRIMEIRA: As partes elegem o foro da Comarca " +
            "de Goiânia/GO para dirimir qualquer controvérsia decorrente " +
            "deste contrato.");
        pdf.adicionarParagrafo(
            "E, por estarem justas, cientes e de acordo com todas as cláusulas " +
            "e condições, as partes assinam este instrumento em 02 (duas) " +
            "vias de igual teor, para que " +
            "produza todos os efeitos legais.");
    }

    private void adicionarIdentificacaoPaciente(EscritorPdf pdf, Cliente cliente)
            throws IOException {

        pdf.adicionarParagrafo("Nome: " + texto(cliente.getNome()));
        pdf.adicionarParagrafo("RG: " + texto(cliente.getRg()));
        pdf.adicionarParagrafo("CPF: " + cpf(cliente.getCpf()));
        pdf.adicionarParagrafo("Endereço: " + endereco(cliente));
        pdf.adicionarParagrafo("Bairro: " + texto(cliente.getBairro()));
        pdf.adicionarParagrafo("Cidade: " + texto(cliente.getCidade()));
        pdf.adicionarParagrafo("Estado: " + uf(cliente.getEstado()));
    }

    // =========================================================
    // DOCUMENTO 2: CARTA DE INFORMAÇÃO
    // =========================================================

    private void adicionarCartaInformacao(EscritorPdf pdf) throws IOException {

        pdf.iniciarDocumento();

        pdf.adicionarTituloDocumento("CARTA DE INFORMAÇÃO AO PACIENTE", 14);
        pdf.adicionarSubtitulo("LENTES DE CONTATO EM RESINA COMPOSTA");

        pdf.adicionarParagrafo(
            "Prezado(a) paciente, esta carta tem como objetivo apresentar " +
            "informações importantes sobre o procedimento de lentes de " +
            "contato em resina composta, seus cuidados, limitações e manutenção.");

        pdf.adicionarTitulo("1. SOBRE O PROCEDIMENTO", 13);
        pdf.adicionarParagrafo(
            "As lentes de contato em resina composta são laminados estéticos " +
            "confeccionados diretamente sobre a superfície visível dos dentes, " +
            "com a finalidade de modificar sua aparência. Elas não recobrem, " +
            "necessariamente, as superfícies linguais e oclusais.");
        pdf.adicionarParagrafo(
            "O procedimento geralmente é realizado em uma única sessão, " +
            "por meio da escultura individual de cada dente.");
        pdf.adicionarParagrafo(
            "O tratamento pode ser indicado para alterações de cor, formato, " +
            "alinhamento e tamanho dos dentes, bem como para fechamento de " +
            "espaços entre eles, conhecidos como diastemas.");
        pdf.adicionarParagrafo(
            "A indicação depende de avaliação individual. A presença de " +
            "higiene bucal inadequada pode contraindicar a realização " +
            "do procedimento.");

        pdf.adicionarTitulo("2. DESGASTE DENTÁRIO", 13);
        pdf.adicionarParagrafo(
            "Na maioria dos casos, o procedimento pode ser realizado sem " +
            "desgaste significativo da estrutura dental. Entretanto, em " +
            "situações específicas, como dentes escurecidos após tratamento " +
            "de canal ou dentes com desalinhamento, podem ser necessários " +
            "pequenos ajustes para alcançar o resultado planejado.");
        pdf.adicionarParagrafo(
            "Quando necessário, a profissional explicará previamente " +
            "os ajustes indicados para o caso.");

        pdf.adicionarTitulo("3. RESPONSABILIDADES DA CIRURGIÃ-DENTISTA", 13);
        pdf.adicionarParagrafo("A profissional compromete-se a:");
        pdf.adicionarLista(
            "Avaliar corretamente a indicação do procedimento;",
            "Seguir os protocolos clínicos adequados;",
            "Explicar os resultados esperados e as limitações do tratamento;",
            "Orientar sobre vantagens, desvantagens e cuidados necessários;",
            "Fornecer orientações relacionadas à saúde bucal e à manutenção.");

        pdf.adicionarTitulo("4. RESPONSABILIDADES DO(A) PACIENTE", 13);
        pdf.adicionarParagrafo("O(a) paciente deverá:");
        pdf.adicionarLista(
            "Seguir as orientações fornecidas pela profissional;",
            "Comunicar qualquer desconforto ou alteração percebida;",
            "Informar sobre bruxismo, doenças periodontais e hábitos alimentares;",
            "Evitar morder tampas de caneta, unhas, caroços de pipoca e objetos duros;",
            "Não utilizar os dentes para abrir embalagens ou garrafas;",
            "Evitar rasgar alimentos utilizando os dentes anteriores.");

        pdf.adicionarTitulo("5. HIGIENE BUCAL", 13);
        pdf.adicionarParagrafo(
            "Para preservar a saúde bucal e contribuir para a conservação " +
            "das restaurações, recomenda-se:");
        pdf.adicionarLista(
            "Utilizar fio dental após as refeições;",
            "Realizar escovação dentária três vezes ao dia;",
            "Manter os cuidados de higiene orientados pela profissional.");
        pdf.adicionarParagrafo(
            "A ausência de uso do fio dental pode favorecer o acúmulo de " +
            "resíduos entre os dentes, inflamação gengival e alterações " +
            "estéticas na região.");

        pdf.adicionarTitulo("6. CUIDADOS COM A ALIMENTAÇÃO NOS PRIMEIROS DIAS", 13);
        pdf.adicionarDestaque(
            "Nos primeiros três dias após o procedimento, recomenda-se " +
            "evitar alimentos e bebidas com pigmentação intensa, como:");
        pdf.adicionarLista(
            "Café;",
            "Refrigerantes escuros, como Coca-Cola;",
            "Açaí;",
            "Cúrcuma;",
            "Vinho;",
            "Suco de uva;",
            "Outros alimentos com pigmentos intensos.");
        pdf.adicionarParagrafo(
            "Esse cuidado é recomendado durante o período inicial de " +
            "estabilização da cor da resina composta.");

        pdf.adicionarTitulo("7. MANUTENÇÃO", 13);
        pdf.adicionarParagrafo(
            "A manutenção periódica é importante para acompanhar as condições " +
            "das restaurações e realizar os cuidados necessários.");
        pdf.adicionarLista(
            "Pacientes não fumantes: manutenção a cada 6 meses;",
            "Pacientes fumantes: manutenção a cada 4 meses.");
        pdf.adicionarDestaque(
            "O valor informado para a manutenção é de R$ 350,00, podendo " +
            "sofrer alterações sem aviso prévio.");

        pdf.adicionarTitulo("8. GARANTIA E REPAROS", 13);
        pdf.adicionarParagrafo(
            "A clínica oferece o prazo de um mês de garantia para ajustes " +
            "e intercorrências relacionadas à quebra das restaurações, " +
            "prestando assistência ao(à) paciente.");
        pdf.adicionarParagrafo(
            "A garantia não contempla danos decorrentes de força excessiva, " +
            "hábitos inadequados ou utilização dos dentes para atividades " +
            "diferentes de sua função natural.");
        pdf.adicionarDestaque(
            "Após o prazo de garantia, o valor informado para reparo é de " +
            "R$ 250,00 por lente, podendo sofrer alterações sem aviso prévio.");

        pdf.adicionarTitulo("9. COLORAÇÃO E RESULTADO ESTÉTICO", 13);
        pdf.adicionarParagrafo(
            "A manutenção periódica não tem como finalidade alterar a cor " +
            "das lentes ou realizar o clareamento dos dentes. A conservação " +
            "da aparência depende também dos hábitos alimentares e da " +
            "higiene bucal.");
        pdf.adicionarParagrafo(
            "A adoção dos cuidados recomendados contribui para preservar " +
            "a aparência das restaurações ao longo do tempo.");

        pdf.adicionarEspaco(15);
        pdf.adicionarParagrafo(
            "Em caso de dúvidas, procure a profissional responsável pelo " +
            "seu tratamento para receber orientações.");
        pdf.adicionarParagrafo("Dra. Fabiane Almeida Cintra Freire");
        pdf.adicionarParagrafo("CRO/DF nº 9980");
    }

    // =========================================================
    // DOCUMENTO 3: TERMO DE CONSENTIMENTO
    // =========================================================

    private void adicionarTermoConsentimento(EscritorPdf pdf, Cliente cliente)
            throws IOException {

        pdf.iniciarDocumento();

        pdf.adicionarTituloDocumento("TERMO DE CONSENTIMENTO", 14);
        pdf.adicionarSubtitulo("LENTES DE CONTATO DENTAL EM RESINA COMPOSTA");

        pdf.adicionarParagrafo(
            "Pelo presente termo, o(a) paciente identificado(a) abaixo " +
            "declara estar ciente das informações apresentadas e manifesta " +
            "seu consentimento para a realização do tratamento odontológico " +
            "com lentes de contato dental em resina composta.");

        pdf.adicionarParagrafo("Nome completo: " + texto(cliente.getNome()));
        pdf.adicionarParagrafo("RG: " + texto(cliente.getRg()));
        pdf.adicionarParagrafo("CPF: " + cpf(cliente.getCpf()));

        pdf.adicionarTitulo("1. CIÊNCIA SOBRE O TRATAMENTO", 13);
        pdf.adicionarParagrafo(
            "Declaro que recebi as informações necessárias sobre o tratamento " +
            "com lentes de contato dental em resina composta, incluindo suas " +
            "características, possibilidades estéticas, limitações e cuidados " +
            "necessários.");
        pdf.adicionarParagrafo(
            "Declaro também que tive a oportunidade de esclarecer minhas " +
            "dúvidas com a CIRURGIÃ-DENTISTA antes da realização do procedimento.");

        pdf.adicionarTitulo("2. ESCOLHA DA COR", 13);
        pdf.adicionarParagrafo(
            "Declaro estar ciente de que a escolha da cor das lentes de " +
            "contato dental é realizada por mim, paciente, durante as " +
            "consultas e com a orientação da profissional.");
        pdf.adicionarParagrafo(
            "Reconheço que a escolha da cor faz parte das decisões estéticas " +
            "do tratamento e que devo manifestar minha preferência antes " +
            "da execução do procedimento.");

        pdf.adicionarTitulo("3. ALTERAÇÕES APÓS A EXECUÇÃO", 13);
        pdf.adicionarDestaque(
            "Estou ciente de que, após a escolha da cor e a execução do " +
            "procedimento, qualquer solicitação de alteração poderá exigir " +
            "a realização de um novo procedimento, com custos adicionais.");
        pdf.adicionarParagrafo(
            "Dessa forma, comprometo-me a avaliar e confirmar minhas escolhas " +
            "antes da execução do tratamento.");

        pdf.adicionarTitulo("4. DECLARAÇÃO DE CONSENTIMENTO", 13);
        pdf.adicionarParagrafo(
            "Declaro que li e compreendi as informações deste termo, que tive " +
            "a oportunidade de esclarecer minhas dúvidas e que estou de " +
            "acordo com as condições aqui apresentadas.");
        pdf.adicionarParagrafo(
            "Manifesto, de forma livre e consciente, meu consentimento para " +
            "a realização do tratamento proposto, conforme planejamento e " +
            "orientações da CIRURGIÃ-DENTISTA.");
    }

    // =========================================================
    // DOCUMENTO 4: AUTORIZAÇÃO DE USO DE IMAGEM
    // =========================================================

    private void adicionarAutorizacaoImagem(
            EscritorPdf pdf, Contrato contrato, Cliente cliente)
            throws IOException {

        pdf.iniciarDocumento();

        pdf.adicionarTituloDocumento("AUTORIZAÇÃO DE USO DE IMAGEM", 14);
        pdf.adicionarSubtitulo("CONSENTIMENTO LIVRE E ESCLARECIDO");

        pdf.adicionarParagrafo(
            "Pelo presente instrumento, o(a) paciente identificado(a) abaixo " +
            "declara estar ciente das condições relacionadas à utilização " +
            "de sua imagem e manifesta sua decisão livre e voluntária.");

        pdf.adicionarParagrafo("Nome completo: " + texto(cliente.getNome()));
        pdf.adicionarParagrafo("RG: " + texto(cliente.getRg()));
        pdf.adicionarParagrafo("CPF: " + cpf(cliente.getCpf()));

        pdf.adicionarTitulo("1. FINALIDADE DA AUTORIZAÇÃO", 13);
        pdf.adicionarParagrafo(
            "Autorizo, de forma gratuita, a utilização de fotografias, vídeos " +
            "e demais registros de imagem realizados durante meu atendimento " +
            "odontológico pela CIRURGIÃ-DENTISTA Dra. Fabiane Almeida Cintra " +
            "Freire, CRO/DF nº 9980.");
        pdf.adicionarParagrafo("A utilização poderá ocorrer para as seguintes finalidades:");
        pdf.adicionarLista(
            "Divulgação em materiais impressos e institucionais da clínica;",
            "Publicações em redes sociais e canais digitais profissionais;",
            "Apresentações de trabalhos científicos;",
            "Participação em congressos, cursos e eventos odontológicos;",
            "Apresentação de casos clínicos e divulgação profissional dos resultados dos tratamentos;",
            "Materiais de divulgação institucional e publicitária relacionados à atividade odontológica.");

        pdf.adicionarTitulo("2. GRATUIDADE E UTILIZAÇÃO", 13);
        pdf.adicionarParagrafo(
            "A autorização, quando concedida, será gratuita, não gerando " +
            "qualquer pagamento, remuneração ou compensação financeira " +
            "ao(à) paciente.");
        pdf.adicionarParagrafo(
            "A utilização poderá envolver diferentes formatos, meios de " +
            "comunicação, publicações e reproduções, respeitadas as finalidades " +
            "informadas neste documento e os limites legais e éticos aplicáveis.");

        pdf.adicionarTitulo("3. IDENTIFICAÇÃO E PRIVACIDADE", 13);
        pdf.adicionarParagrafo(
            "Estou ciente de que os registros utilizados poderão representar " +
            "minha condição clínica e os resultados específicos do meu tratamento.");
        pdf.adicionarParagrafo(
            "A utilização da imagem deverá respeitar minha dignidade, " +
            "privacidade e os direitos relacionados aos meus dados pessoais, " +
            "observando a legislação aplicável.");
        pdf.adicionarParagrafo(
            "A autorização não permite a utilização da minha imagem de maneira " +
            "descontextualizada ou que possa causar constrangimento ou prejuízo " +
            "à minha honra.");

        pdf.adicionarTitulo("4. CARÁTER VOLUNTÁRIO", 13);
        pdf.adicionarDestaque("Declaro estar ciente de que esta autorização é inteiramente opcional.");
        pdf.adicionarParagrafo(
            "Minha decisão de autorizar ou não autorizar o uso da imagem não " +
            "interfere na realização do tratamento, na qualidade do atendimento " +
            "ou na relação profissional com a CIRURGIÃ-DENTISTA.");
        pdf.adicionarParagrafo(
            "Também estou ciente de que poderei solicitar informações sobre " +
            "a utilização dos registros e exercer os direitos previstos na " +
            "legislação aplicável.");

        pdf.adicionarTitulo("5. DECLARAÇÃO FINAL", 13);
        pdf.adicionarParagrafo(
            "Declaro que li e compreendi as informações deste documento, " +
            "que tive a oportunidade de esclarecer minhas dúvidas e que " +
            "minha decisão será manifestada livremente por meio da opção abaixo.");

        pdf.adicionarTitulo("MANIFESTAÇÃO DO(A) PACIENTE", 13);
        pdf.adicionarDestaque("Decisão registrada: " + decisaoImagem(contrato.getAutorizacaoImagem()));
        pdf.adicionarDestaque(
            "A recusa da autorização de imagem não impede a realização " +
            "do tratamento odontológico.");
    }

    // =========================================================
    // DOCUMENTO 5: INSTRUÇÕES PÓS-PROCEDIMENTO
    // =========================================================

    private void adicionarInstrucoesPosProcedimento(EscritorPdf pdf)
            throws IOException {

        pdf.iniciarDocumento();

        pdf.adicionarTituloDocumento("INSTRUÇÕES E CUIDADOS APÓS A REALIZAÇÃO DAS LENTES DE CONTATO EM RESINA", 14);
        pdf.adicionarSubtitulo("DRA. FABIANE CINTRA — ODONTOLOGIA ESTÉTICA");

        pdf.adicionarParagrafo(
            "Para preservar a estética, a qualidade e a durabilidade das " +
            "suas lentes de contato em resina composta, é fundamental seguir " +
            "as orientações abaixo.");

        pdf.adicionarTitulo("1. CUIDADOS COM A ALIMENTAÇÃO", 13);
        pdf.adicionarDestaque(
            "Nos primeiros 3 (três) dias após o procedimento, recomendamos " +
            "evitar alimentos e bebidas com pigmentação intensa, pois a " +
            "resina passa por um processo de estabilização da cor.");
        pdf.adicionarParagrafo("Evite, principalmente:");
        pdf.adicionarLista(
            "Café;",
            "Refrigerantes escuros, como Coca-Cola;",
            "Açaí;",
            "Vinho tinto;",
            "Suco de uva;",
            "Alimentos com cúrcuma e outros pigmentos fortes.");

        pdf.adicionarTitulo("2. HIGIENE BUCAL", 13);
        pdf.adicionarParagrafo(
            "A higiene bucal adequada é indispensável para a conservação " +
            "das lentes e para a saúde dos dentes e gengivas.");
        pdf.adicionarLista(
            "Escove os dentes pelo menos 3 (três) vezes ao dia;",
            "Utilize fio dental após as refeições;",
            "Mantenha acompanhamento odontológico periódico;",
            "Evite acumular resíduos alimentares entre os dentes.");
        pdf.adicionarParagrafo(
            "A ausência de higiene adequada, especialmente do uso do fio " +
            "dental, pode favorecer inflamações gengivais, acúmulo de resíduos " +
            "e alterações na aparência dos dentes.");

        pdf.adicionarTitulo("3. CUIDADOS PARA EVITAR FRATURAS", 13);
        pdf.adicionarParagrafo(
            "As lentes de resina exigem alguns cuidados durante a alimentação " +
            "e nas atividades do dia a dia. Evite utilizar os dentes para:");
        pdf.adicionarLista(
            "Roer unhas;",
            "Morder canetas ou objetos rígidos;",
            "Abrir embalagens;",
            "Abrir garrafas;",
            "Morder balas muito duras ou alimentos rígidos;",
            "Morder diretamente alimentos muito resistentes com os dentes da frente.");
        pdf.adicionarParagrafo(
            "Ao consumir alimentos mais duros, procure utilizar os dentes " +
            "posteriores, respeitando sempre os limites de sua mastigação.");

        pdf.adicionarTitulo("4. MANUTENÇÃO PERIÓDICA", 13);
        pdf.adicionarParagrafo(
            "A manutenção profissional é importante para preservar o acabamento, " +
            "o brilho e a qualidade estética das lentes de resina.");
        pdf.adicionarParagrafo("Recomendamos os seguintes intervalos:");
        pdf.adicionarLista(
            "Pacientes não fumantes: manutenção a cada 6 (seis) meses.",
            "Pacientes fumantes: manutenção a cada 4 (quatro) meses.");
        pdf.adicionarDestaque(
            "O valor informado para a manutenção é de R$ 350,00, podendo " +
            "sofrer alterações sem aviso prévio.");
        pdf.adicionarParagrafo(
            "A manutenção tem como objetivo conservar o acabamento e o brilho " +
            "da resina. Ela não tem a finalidade de alterar a cor das lentes " +
            "ou realizar clareamento dental.");

        pdf.adicionarTitulo("5. GARANTIA E ASSISTÊNCIA", 13);
        pdf.adicionarParagrafo(
            "A clínica oferece o prazo de garantia de 1 (um) mês para ajustes " +
            "e eventuais quebras, conforme as condições estabelecidas no " +
            "contrato de prestação de serviços.");
        pdf.adicionarParagrafo(
            "A garantia não contempla danos decorrentes de utilização " +
            "inadequada, força excessiva ou hábitos prejudiciais à conservação " +
            "das lentes.");
        pdf.adicionarDestaque(
            "Após o período de garantia, o valor informado para reparo é de " +
            "R$ 250,00 por lente, podendo sofrer alterações sem aviso prévio.");

        pdf.adicionarTitulo("6. CONSIDERAÇÕES IMPORTANTES", 13);
        pdf.adicionarParagrafo(
            "A durabilidade das lentes depende de diversos fatores, incluindo " +
            "os hábitos do paciente, a higiene bucal, a alimentação e a " +
            "realização das manutenções recomendadas.");
        pdf.adicionarParagrafo(
            "O acompanhamento periódico permite avaliar as condições das " +
            "lentes e identificar a necessidade de eventuais ajustes.");
        pdf.adicionarParagrafo(
            "Em caso de desconforto, alteração ou fratura, entre em contato " +
            "com a clínica para receber orientação profissional.");
    }

    // =========================================================
    // DATA E ASSINATURAS (somente no final)
    // =========================================================

    private void adicionarAssinaturas(EscritorPdf pdf, Cliente cliente)
            throws IOException {

        // Mantém data e assinaturas juntas na mesma página.
        pdf.garantirEspaco(200);

        adicionarDataDocumento(pdf);

        pdf.adicionarTitulo("ASSINATURAS", 13);

        pdf.adicionarParagrafo(
            "Este documento é assinado eletronicamente. As assinaturas " +
            "são registradas no relatório anexado ao final e se referem " +
            "a todos os documentos deste arquivo.");

        pdf.adicionarEspaco(10);
        pdf.adicionarCampos(
            "Paciente",
            texto(cliente.getNome()) + "\nCPF: " + cpf(cliente.getCpf()),
            "Cirurgiã-dentista",
            "Dra. Fabiane Almeida Cintra Freire\nCRO/DF nº 9980");
    }

    private void adicionarDataDocumento(EscritorPdf pdf) throws IOException {

        String data = LocalDate.now(ZoneId.of("America/Sao_Paulo"))
            .format(FORMATO_DATA);

        pdf.adicionarEspaco(15);
        pdf.adicionarParagrafo("Brasília, " + data + ".");
    }

    // =========================================================
    // FORMATAÇÃO DE VALORES E TEXTOS
    // =========================================================

    private String formatarValor(BigDecimal valor) {

        if (valor == null) {
            return "Não informado";
        }

        return NumberFormat.getCurrencyInstance(LOCALE).format(valor);
    }

    private String texto(String valor) {

        if (valor == null || valor.isBlank()) {
            return "Não informado";
        }

        String limpo = valor.trim();

        if (limpo.equalsIgnoreCase("NAO")) {
            return "Não";
        }

        return limpo.equalsIgnoreCase("SIM") ? "Sim" : limpo;
    }

    private String decisaoImagem(String valor) {

        String decisao = texto(valor);

        if (decisao.equals("Sim")) {
            return "Autorizo";
        }

        return decisao.equals("Não") ? "Não autorizo" : decisao;
    }

    private String cpf(String valor) {
        return texto(valor).replaceFirst(
            "^(\\d{3})(\\d{3})(\\d{3})(\\d{2})$", "$1.$2.$3-$4");
    }

    private String telefone(String valor) {
        return texto(valor).replaceFirst(
            "^(\\d{2})(\\d{4,5})(\\d{4})$", "($1) $2-$3");
    }

    private String cep(String valor) {
        return texto(valor).replaceFirst("^(\\d{5})(\\d{3})$", "$1-$2");
    }

    private String uf(String valor) {
        String estado = texto(valor);
        return estado.length() == 2 ? estado.toUpperCase(LOCALE) : estado;
    }

    private String endereco(Cliente cliente) {

        StringBuilder endereco = new StringBuilder();

        adicionarParteEndereco(endereco, cliente.getLogradouro());
        adicionarParteEndereco(endereco, cliente.getNumero());
        adicionarParteEndereco(endereco, cliente.getComplemento());

        return endereco.isEmpty() ? "Não informado" : endereco.toString();
    }

    private void adicionarParteEndereco(StringBuilder endereco, String parte) {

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

        private static final float MARGEM = 55;
        private static final float LARGURA_PAGINA = PDRectangle.A4.getWidth();
        private static final float ALTURA_PAGINA = PDRectangle.A4.getHeight();

        private static final float LIMITE_INFERIOR = 75;
        private static final float RECUO_LISTA = 18;

        // Cores da identidade visual da clínica.
        private static final float BEGE_R = 220 / 255f;
        private static final float BEGE_G = 207 / 255f;
        private static final float BEGE_B = 178 / 255f;

        private static final float DOURADO_R = 150 / 255f;
        private static final float DOURADO_G = 117 / 255f;
        private static final float DOURADO_B = 42 / 255f;

        private final PDDocument documento;

        private PDPageContentStream conteudo;

        private final PDType0Font fonte;
        private final PDType0Font fonteNegrito;

        private float posicaoY;
        private int numeroPagina = 0;

        EscritorPdf(PDDocument documento) throws IOException {
            this.documento = documento;
            this.fonte = carregarFonte("fonts/DejaVuSans.ttf");
            this.fonteNegrito = carregarFonte("fonts/DejaVuSans-Bold.ttf");
            criarPagina();
        }

        private PDType0Font carregarFonte(String caminho) throws IOException {
            try (InputStream arquivo =
                    new ClassPathResource(caminho).getInputStream()) {
                return PDType0Font.load(documento, arquivo);
            }
        }

        // ---------- Páginas ----------

        private void criarPagina() throws IOException {

            PDPage pagina = new PDPage(PDRectangle.A4);
            documento.addPage(pagina);
            numeroPagina++;

            conteudo = new PDPageContentStream(documento, pagina);
            posicaoY = ALTURA_PAGINA - MARGEM;

            // Linha decorativa superior.
            desenharLinhaBege(ALTURA_PAGINA - 30, LARGURA_PAGINA - MARGEM, 1.2f);
        }

        private void fecharPagina() throws IOException {

            if (conteudo == null) {
                return;
            }

            PDPageContentStream conteudoAtual = conteudo;

            try {
                adicionarRodape();
            } finally {
                conteudo = null;
                conteudoAtual.close();
            }
        }

        private void novaPagina() throws IOException {
            fecharPagina();
            criarPagina();
        }

        // Continua na mesma página se sobrar espaço para um bom começo.
        private void iniciarDocumento() throws IOException {
            if (posicaoY - 280 < LIMITE_INFERIOR) {
                novaPagina();
            } else {
                posicaoY -= 30;
            }
        }

        // Abre uma nova página se não houver a altura pedida.
        private void garantirEspaco(float altura) throws IOException {
            if (posicaoY - altura < LIMITE_INFERIOR) {
                novaPagina();
            }
        }

        // ---------- Linhas e rodapé ----------

        private void desenharLinhaBege(float y, float xFinal, float espessura)
                throws IOException {

            conteudo.setStrokingColor(BEGE_R, BEGE_G, BEGE_B);
            conteudo.setLineWidth(espessura);
            conteudo.moveTo(MARGEM, y);
            conteudo.lineTo(xFinal, y);
            conteudo.stroke();
        }

        private void adicionarRodape() throws IOException {

            desenharLinhaBege(48, LARGURA_PAGINA - MARGEM, 0.8f);

            float cinzaClaro = 130 / 255f;

            escreverRodape("DRA. FABIANE CINTRA", fonteNegrito, 7, MARGEM,
                DOURADO_R, DOURADO_G, DOURADO_B);

            escreverRodape("| ODONTOLOGIA ESTÉTICA", fonte, 6, MARGEM + 105,
                cinzaClaro, cinzaClaro, cinzaClaro);

            String numero = String.valueOf(numeroPagina);

            escreverRodape(numero, fonte, 8,
                LARGURA_PAGINA - MARGEM - medirTexto(numero, fonte, 8),
                cinzaClaro, cinzaClaro, cinzaClaro);
        }

        private void escreverRodape(String texto, PDType0Font f, float tamanho,
                float x, float r, float g, float b) throws IOException {

            conteudo.beginText();
            conteudo.setFont(f, tamanho);
            conteudo.setNonStrokingColor(r, g, b);
            conteudo.newLineAtOffset(x, 33);
            conteudo.showText(texto);
            conteudo.endText();
        }

        // ---------- Blocos de texto ----------

        // Diamante da identidade visual, desenhado em vetor (grade 24x24).
        private void adicionarLogo() throws IOException {

            float escala = 1.7f;
            float x = (LARGURA_PAGINA - 24 * escala) / 2;
            float topo = posicaoY + 18;

            conteudo.setStrokingColor(DOURADO_R, DOURADO_G, DOURADO_B);
            conteudo.setLineWidth(1.6f);
            conteudo.setLineJoinStyle(1);

            // Contorno, linha central e facetas.
            tracar(x, topo, escala, 6, 3, 18, 3, 22, 9, 12, 22, 2, 9, 6, 3);
            tracar(x, topo, escala, 2, 9, 22, 9);
            tracar(x, topo, escala, 11, 3, 8, 9, 12, 22, 16, 9, 13, 3);

            posicaoY = topo - 22 * escala - 26;
        }

        private void tracar(float x, float topo, float escala, float... pontos)
                throws IOException {

            conteudo.moveTo(x + pontos[0] * escala, topo - pontos[1] * escala);

            for (int i = 2; i < pontos.length; i += 2) {
                conteudo.lineTo(
                    x + pontos[i] * escala, topo - pontos[i + 1] * escala);
            }

            conteudo.stroke();
        }

        // Título de seção, alinhado à esquerda.
        private void adicionarTitulo(String titulo, float tamanho)
                throws IOException {

            // Evita título sozinho no pé da página.
            garantirEspaco(tamanho + 60);
            posicaoY -= 10;

            escreverBloco(titulo.toUpperCase(Locale.ROOT),
                Math.min(tamanho, 12), 5, 9, fonteNegrito, 150, 117, 42, 0);

            desenharLinhaBege(
                posicaoY + Math.min(tamanho, 12) + 8, MARGEM + 75, 0.7f);

            posicaoY -= 6;
        }

        // Título principal de cada documento, centralizado.
        private void adicionarTituloDocumento(String titulo, float tamanho)
                throws IOException {

            garantirEspaco(tamanho + 80);
            escreverCentralizado(titulo.toUpperCase(Locale.ROOT), tamanho,
                150, 117, 42);
            posicaoY -= 6;
        }

        private void adicionarSubtitulo(String subtitulo) throws IOException {
            escreverCentralizado(subtitulo, 10, 100, 100, 100);
            posicaoY -= 12;
        }

        private void escreverCentralizado(String texto, float tamanho,
                int r, int g, int b) throws IOException {

            float largura = LARGURA_PAGINA - (MARGEM * 2);

            for (String linha : quebrar(texto, fonteNegrito, tamanho, largura)) {
                float recuo =
                    (largura - medirTexto(linha, fonteNegrito, tamanho)) / 2;
                escreverLinha(linha, tamanho, 6, fonteNegrito, r, g, b, recuo);
            }
        }

        private void adicionarParagrafo(String texto) throws IOException {
            int fimRotulo = texto.indexOf(':');

            // Nome da cláusula em linha própria e em negrito.
            if (texto.startsWith("CLÁUSULA") && fimRotulo > 0) {
                garantirEspaco(45);
                escreverBloco(texto.substring(0, fimRotulo + 1), 9.5f, 4, 1,
                    fonteNegrito, 150, 117, 42, 0);
                texto = texto.substring(fimRotulo + 1).trim();
            }

            escreverBloco(texto, 9.5f, 4, 6, fonte, 65, 65, 65, 0);
        }

        // Caixa com fundo bege e barra dourada para valores e avisos.
        private void adicionarDestaque(String texto) throws IOException {

            float largura = LARGURA_PAGINA - (MARGEM * 2);
            List<String> linhas =
                quebrar(texto, fonteNegrito, 9.5f, largura - 28);
            float altura = linhas.size() * 14 + 14;

            garantirEspaco(altura);

            float topo = posicaoY + 10;

            conteudo.setNonStrokingColor(248 / 255f, 244 / 255f, 234 / 255f);
            conteudo.addRect(MARGEM, topo - altura, largura, altura);
            conteudo.fill();

            conteudo.setNonStrokingColor(DOURADO_R, DOURADO_G, DOURADO_B);
            conteudo.addRect(MARGEM, topo - altura, 3, altura);
            conteudo.fill();

            posicaoY = topo - 17;

            for (String linha : linhas) {
                escreverLinha(linha, 9.5f, 4.5f, fonteNegrito, 55, 45, 25, 14);
            }

            posicaoY = topo - altura - 16;
        }

        private void adicionarLista(String... itens) throws IOException {
            for (String item : itens) {
                if (item != null && !item.isBlank()) {
                    escreverBloco("• " + item, 9.5f, 3, 3, fonte,
                        80, 80, 80, RECUO_LISTA);
                }
            }
        }

        // Pares de rótulo e valor, dispostos em duas colunas.
        private void adicionarCampos(String... pares) throws IOException {

            float coluna = (LARGURA_PAGINA - (MARGEM * 2)) / 2;

            for (int i = 0; i < pares.length; i += 4) {

                List<String> esquerda =
                    quebrar(pares[i + 1], fonte, 9.5f, coluna - 12);
                List<String> direita = i + 3 < pares.length
                    ? quebrar(pares[i + 3], fonte, 9.5f, coluna - 12)
                    : List.of();

                int linhas = Math.max(esquerda.size(), direita.size());

                garantirEspaco(13 + linhas * 13);

                float topo = posicaoY;
                escreverCampo(pares[i], esquerda, 0);
                float fimEsquerda = posicaoY;

                if (i + 3 < pares.length) {
                    posicaoY = topo;
                    escreverCampo(pares[i + 2], direita, coluna);
                }

                posicaoY = Math.min(fimEsquerda, posicaoY) - 5;
            }
        }

        private void escreverCampo(String rotulo, List<String> valor,
                float recuo) throws IOException {

            escreverLinha(rotulo, 8, 4, fonteNegrito, 120, 120, 120, recuo);

            for (String linha : valor) {
                escreverLinha(linha, 9.5f, 3.5f, fonte, 45, 45, 45, recuo);
            }
        }

        private List<String> quebrar(String texto, PDType0Font f,
                float tamanho, float larguraMaxima) throws IOException {

            List<String> linhas = new ArrayList<>();

            for (String paragrafo : texto.split("\\R")) {

                StringBuilder linha = new StringBuilder();

                for (String palavra : paragrafo.trim().split("\\s+")) {

                    if (!linha.isEmpty() && medirTexto(
                            linha + " " + palavra, f, tamanho) > larguraMaxima) {
                        linhas.add(linha.toString());
                        linha.setLength(0);
                    }

                    if (!linha.isEmpty()) {
                        linha.append(' ');
                    }

                    // Palavras maiores que a linha são divididas.
                    for (char c : palavra.toCharArray()) {
                        if (!linha.isEmpty() && medirTexto(
                                linha.toString() + c, f, tamanho) > larguraMaxima) {
                            linhas.add(linha.toString());
                            linha.setLength(0);
                        }
                        linha.append(c);
                    }
                }

                linhas.add(linha.toString());
            }

            return linhas;
        }

        // ---------- Quebra de linhas ----------

        private void escreverBloco(String texto, float tamanho,
                float entreLinhas, float aposParagrafo, PDType0Font f,
                int r, int g, int b, float recuo) throws IOException {

            if (texto == null) {
                return;
            }

            float larguraMaxima = LARGURA_PAGINA - (MARGEM * 2) - recuo;

            for (String paragrafo : texto.split("\\R", -1)) {

                if (paragrafo.isBlank()) {
                    posicaoY -= aposParagrafo;
                    continue;
                }

                StringBuilder linha = new StringBuilder();

                for (String palavra : paragrafo.trim().split("\\s+")) {

                    String teste = linha.isEmpty()
                        ? palavra
                        : linha + " " + palavra;

                    if (medirTexto(teste, f, tamanho) > larguraMaxima
                            && !linha.isEmpty()) {
                        escreverLinha(linha.toString(), tamanho, entreLinhas,
                            f, r, g, b, recuo);
                        linha.setLength(0);
                    }

                    if (linha.isEmpty()
                            && medirTexto(palavra, f, tamanho) > larguraMaxima) {
                        escreverPalavraGrande(palavra, tamanho, entreLinhas,
                            f, r, g, b, recuo, larguraMaxima);
                    } else {
                        if (!linha.isEmpty()) {
                            linha.append(" ");
                        }
                        linha.append(palavra);
                    }
                }

                if (!linha.isEmpty()) {
                    escreverLinha(linha.toString(), tamanho, entreLinhas,
                        f, r, g, b, recuo);
                }

                posicaoY -= aposParagrafo;
            }
        }

        private void escreverPalavraGrande(String palavra, float tamanho,
                float entreLinhas, PDType0Font f, int r, int g, int b,
                float recuo, float larguraMaxima) throws IOException {

            StringBuilder parte = new StringBuilder();

            for (char caractere : palavra.toCharArray()) {

                if (medirTexto(parte.toString() + caractere, f, tamanho)
                        > larguraMaxima && !parte.isEmpty()) {
                    escreverLinha(parte.toString(), tamanho, entreLinhas,
                        f, r, g, b, recuo);
                    parte.setLength(0);
                }

                parte.append(caractere);
            }

            if (!parte.isEmpty()) {
                escreverLinha(parte.toString(), tamanho, entreLinhas,
                    f, r, g, b, recuo);
            }
        }

        private float medirTexto(String texto, PDType0Font f, float tamanho)
                throws IOException {

            return f.getStringWidth(texto) / 1000f * tamanho;
        }

        private void escreverLinha(String texto, float tamanho,
                float entreLinhas, PDType0Font f, int r, int g, int b,
                float recuo) throws IOException {

            if (texto == null || texto.isEmpty()) {
                return;
            }

            if (conteudo == null) {
                throw new IllegalStateException(
                    "Não existe uma página aberta para escrever o texto.");
            }

            if (posicaoY < LIMITE_INFERIOR) {
                novaPagina();
            }

            conteudo.beginText();

            try {
                conteudo.setFont(f, tamanho);
                conteudo.setNonStrokingColor(r / 255f, g / 255f, b / 255f);
                conteudo.newLineAtOffset(MARGEM + recuo, posicaoY);
                conteudo.showText(texto);
            } finally {
                conteudo.endText();
            }

            posicaoY -= tamanho + entreLinhas;
        }

        private void adicionarEspaco(float espaco) {
            if (espaco > 0) {
                posicaoY -= espaco;
            }
        }
    }
}