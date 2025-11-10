package com.modular.rag.module.vectors.usecase;

import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Log4j2
public class IngestionService {

    private final VectorStore vectorStore;
    private final PdfDocumentReaderConfig pdfDocumentReaderConfig;

    @Value("classpath:documents/eco-carmesi.pdf")
    private Resource ecoCarmesi;

    @Value("classpath:documents/reino-sombras.pdf")
    private Resource reinoSombras;

    public IngestionService(VectorStore vectorStore, PdfDocumentReaderConfig pdfDocumentReaderConfig) {
        this.vectorStore = vectorStore;
        this.pdfDocumentReaderConfig = pdfDocumentReaderConfig;
    }

    @PostConstruct
    void execute() {
        log.info("Running Ingestion service");

        List<Document> documents = new ArrayList<>();
        var pdfReader1 = new PagePdfDocumentReader(ecoCarmesi, pdfDocumentReaderConfig);
        documents.addAll(pdfReader1.get());

        var pdfReader2 = new PagePdfDocumentReader(reinoSombras, pdfDocumentReaderConfig);
        documents.addAll(pdfReader2.get());

        vectorStore.add(documents);
    }
}
