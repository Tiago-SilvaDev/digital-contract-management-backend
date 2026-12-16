package com.contrato.clinica;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class GerarPdfTeste {

    public static void main(String[] args) throws IOException {

        File pasta = new File("arquivos-teste");

        if (!pasta.exists()) {
            pasta.mkdirs();
        }

        try (PDDocument documento = new PDDocument()) {

            PDPage pagina = new PDPage();
            documento.addPage(pagina);

            try (PDPageContentStream conteudo =
                    new PDPageContentStream(documento, pagina)) {

                conteudo.beginText();
                conteudo.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),
                        18
                );
                conteudo.newLineAtOffset(100, 700);
                conteudo.showText("CONTRATO DE TESTE");
                conteudo.endText();

                conteudo.beginText();
                conteudo.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                        12
                );
                conteudo.newLineAtOffset(100, 660);
                conteudo.showText("Documento ficticio para testar a Autentique.");
                conteudo.endText();

                conteudo.beginText();
                conteudo.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                        12
                );
                conteudo.newLineAtOffset(100, 630);
                conteudo.showText("Nenhum dado real de paciente foi utilizado.");
                conteudo.endText();
            }

            documento.save("arquivos-teste/contrato-teste.pdf");
        }

        System.out.println("PDF de teste criado com sucesso!");
    }
}
