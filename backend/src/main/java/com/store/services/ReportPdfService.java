
package com.store.services;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ReportPdfService {
	
	private static final Logger log = LoggerFactory.getLogger(ReportPdfService.class);

	public byte[] generatePdf(String templateName, String reportTitle, List<Map<String, Object>> rows) {

		try (InputStream input = new ClassPathResource("reports/" + templateName).getInputStream()) {

			JasperReport jasperReport = JasperCompileManager.compileReport(input);

			Map<String, Object> parameters = new HashMap<>();

			parameters.put("REPORT_TITLE", reportTitle);
			parameters.put("GENERATED_AT", new Date());

			List<Map<String, ?>> reportRows = new ArrayList<>(rows);

			JRMapCollectionDataSource dataSource = new JRMapCollectionDataSource(reportRows);

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

			return JasperExportManager.exportReportToPdf(jasperPrint);

		} catch (IOException | JRException e) {
			 log.error("Failed to generate JasperReports PDF.", e);

			    Throwable current = e;

			    while (current != null) {
			        log.error(
			            "Exception: {} | Message: {}",
			            current.getClass().getName(),
			            current.getMessage()
			        );

			        if (current instanceof org.xml.sax.SAXParseException sax) {
			            log.error(
			                "XML parsing error at line {}, column {}",
			                sax.getLineNumber(),
			                sax.getColumnNumber()
			            );
			        }

			        if (current instanceof org.xml.sax.SAXException sax
			                && sax.getException() != null
			                && sax.getException() != current) {
			            log.error("Nested SAX exception:", sax.getException());
			        }

			        current = current.getCause();
			    }

			    throw new IllegalStateException("Unable to generate PDF report.", e);
			
		}
	}
}
