package it.fina.officina.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import it.fina.officina.persistence.entity.Ingresso;
import it.fina.officina.persistence.entity.Proprietario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Crea il file Excel con i veicoli presenti in officina oggi.
 */
@ApplicationScoped
public class ExportExcelService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final String[] INTESTAZIONI = {
        "Targa", "Proprietario", "Telefono", "Email", "Stato",
        "Ingresso", "Inizio lavorazione", "Fine lavorazione", "Ritiro", "Note"
    };

    @Inject
    OfficinaService officinaService;

    public byte[] creaExcelPresentiOggi() {
        List<Ingresso> presenti = officinaService.presentiInData(LocalDate.now());

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Sheet foglio = workbook.createSheet("Presenti oggi");
            scriviIntestazioni(workbook, foglio);

            int numeroRiga = 1;
            for (Ingresso ingresso : presenti) {
                Proprietario proprietario = ingresso.getVeicolo().getProprietario();
                Row riga = foglio.createRow(numeroRiga);
                riga.createCell(0).setCellValue(ingresso.getVeicolo().getTarga());
                riga.createCell(1).setCellValue(proprietario.getNome() + " " + proprietario.getCognome());
                riga.createCell(2).setCellValue(proprietario.getTelefono());
                riga.createCell(3).setCellValue(proprietario.getEmail() == null ? "" : proprietario.getEmail());
                riga.createCell(4).setCellValue(ingresso.getStato().getEtichetta());
                riga.createCell(5).setCellValue(formatta(ingresso.getDataIngresso()));
                riga.createCell(6).setCellValue(formatta(ingresso.getDataInizioLavorazione()));
                riga.createCell(7).setCellValue(formatta(ingresso.getDataFineLavorazione()));
                riga.createCell(8).setCellValue(formatta(ingresso.getDataRitiro()));
                riga.createCell(9).setCellValue(ingresso.getNote() == null ? "" : ingresso.getNote());
                numeroRiga++;
            }

            for (int colonna = 0; colonna < INTESTAZIONI.length; colonna++) {
                foglio.autoSizeColumn(colonna);
            }

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Errore nella creazione del file Excel", e);
        }
    }

    private void scriviIntestazioni(Workbook workbook, Sheet foglio) {
        Font grassetto = workbook.createFont();
        grassetto.setBold(true);
        CellStyle stileIntestazione = workbook.createCellStyle();
        stileIntestazione.setFont(grassetto);

        Row intestazione = foglio.createRow(0);
        for (int i = 0; i < INTESTAZIONI.length; i++) {
            Cell cella = intestazione.createCell(i);
            cella.setCellValue(INTESTAZIONI[i]);
            cella.setCellStyle(stileIntestazione);
        }
    }

    private String formatta(LocalDateTime data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_DATA);
    }
}
