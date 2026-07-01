package com.newsmania.service.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.newsmania.service.entity.Article;
import com.newsmania.service.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfGenerationService {

    private final ArticleRepository articleRepository;

    @Transactional(readOnly = true)
    public byte[] generateDailyCurrentAffairsPdf() {
        // 1. Fetch the last 24 hours of tagged news
//        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
//        List<Article> articles = articleRepository.findDailyEducationalNews(yesterday);

        List<Article> articles = articleRepository.findDailyEducationalNews();
        System.out.println(" NUMBER OF ARTICLES FOR PDF: " + articles.size()); // ADD THIS

        // 2. Setup the PDF Document
        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // --- FONTS ---
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, java.awt.Color.BLACK);
            Font dateFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12, java.awt.Color.DARK_GRAY);
            Font headlineFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, java.awt.Color.BLUE);
            Font subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, java.awt.Color.BLACK);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 12, java.awt.Color.BLACK);

            // --- TITLE PAGE / HEADER ---
            Paragraph title = new Paragraph("NEWSMANIA", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Daily Current Affairs & Study Notes", subHeaderFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            document.add(subtitle);

            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            Paragraph date = new Paragraph("Generated on: " + dateStr, dateFont);
            date.setAlignment(Element.ALIGN_CENTER);
            date.setSpacingAfter(20);
            document.add(date);

            document.add(new Paragraph("---------------------------------------------------------------------------------------------------"));

            // --- NO NEWS CHECK ---
            if (articles.isEmpty()) {
                document.add(new Paragraph("No educational news processed for today yet. Check back later!", bodyFont));
            } else {
                // --- LOOP THROUGH ARTICLES ---
                for (int i = 0; i < articles.size(); i++) {
                    Article article = articles.get(i);

                    // Headline
                    Paragraph headline = new Paragraph((i + 1) + ". " + article.getTitle(), headlineFont);
                    headline.setSpacingBefore(15);
                    headline.setSpacingAfter(5);
                    document.add(headline);

                    // Exam Relevance Box
                    Paragraph examRel = new Paragraph("Target Exams: " + article.getMetadata().getExamRelevance(), dateFont);
                    examRel.setSpacingAfter(10);
                    document.add(examRel);

                    // AI Summary
                    document.add(new Paragraph("Key Highlights:", subHeaderFont));
                    Paragraph summary = new Paragraph(article.getMetadata().getAiSummary(), bodyFont);
                    summary.setSpacingAfter(10);
                    document.add(summary);

                    // Vocabulary
                    if (article.getMetadata().getKeyVocabulary() != null && !article.getMetadata().getKeyVocabulary().isEmpty()) {
                        document.add(new Paragraph("Vocabulary Builder:", subHeaderFont));
                        Paragraph vocab = new Paragraph(article.getMetadata().getKeyVocabulary(), bodyFont);
                        vocab.setSpacingAfter(10);
                        document.add(vocab);
                    }

                    // Separator
                    document.add(new Paragraph("---------------------------------------------------------------------------------------------------"));
                }
            }

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }
}