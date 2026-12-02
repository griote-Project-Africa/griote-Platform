package com.grioteproject.platform.mail.infra;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The building blocks every template shares: the fixed frame and the inline-styled pieces inside it. */
@Component
public class EmailLayout {
    private static final String FONT = "-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif";
    private static final Pattern LINK = Pattern.compile("<a\\s[^>]*href=\"([^\"]*)\"[^>]*>(.*?)</a>", Pattern.DOTALL);
    private static final Pattern BLOCK_END = Pattern.compile("</(p|h[1-6]|li|tr|table|div|blockquote)>|<br\\s*/?>", Pattern.CASE_INSENSITIVE);

    private final String siteUrl;

    public EmailLayout(@Value("${app.site.url:http://localhost:5173}") String siteUrl) {
        this.siteUrl = siteUrl.endsWith("/") ? siteUrl.substring(0, siteUrl.length() - 1) : siteUrl;
    }

    /** The HTML email in its frame, and the same body as plain text. */
    public RenderedEmail email(String subject, String title, String body, String note) {
        return new RenderedEmail(subject, frame(title, body, note), text(body) + "\n\n--\n" + text(note) + "\n" + siteUrl);
    }

    /** Plain text of an HTML fragment: links keep their address, blocks become paragraphs. */
    String text(String html) {
        Matcher links = LINK.matcher(html);
        StringBuilder withUrls = new StringBuilder();
        while (links.find()) {
            String url = links.group(1);
            String label = links.group(2).replaceAll("<[^>]+>", "").trim();
            String plain = label.isEmpty() || label.equals(url) ? url : label + " : " + url;
            links.appendReplacement(withUrls, Matcher.quoteReplacement(plain));
        }
        links.appendTail(withUrls);
        String text = BLOCK_END.matcher(withUrls).replaceAll("\n\n")
                .replaceAll("<li[^>]*>", "- ")
                .replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&");
        return text.lines().map(String::strip).reduce((a, b) -> a + "\n" + b).orElse("")
                .replaceAll("\n{3,}", "\n\n").strip();
    }

    /** An absolute link to a page of the site. */
    public String url(String path) {
        return siteUrl + (path.startsWith("/") ? path : "/" + path);
    }

    /** The fixed frame around every HTML email: a dark band, a white reading column, a quiet footer. */
    public String frame(String title, String body, String note) {
        return """
                <!DOCTYPE html>
                <html lang="fr">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <meta name="color-scheme" content="light">
                <meta name="supported-color-schemes" content="light">
                <title>%1$s</title>
                </head>
                <body style="margin:0;padding:0;background-color:#f4f5f8;">
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0" style="background-color:#f4f5f8;">
                    <tr>
                      <td align="center" style="padding:24px 8px 32px 8px;">
                        <table role="presentation" width="600" cellspacing="0" cellpadding="0" border="0" style="max-width:600px;width:100%%;">
                          <tr>
                            <td style="background-color:#1a2035;padding:18px 24px;border-radius:4px 4px 0 0;font-family:%3$s;font-size:20px;font-weight:700;color:#c48b1a;">
                              <a href="%2$s" style="text-decoration:none;color:#c48b1a;">Fondation Griote</a>
                            </td>
                          </tr>
                          <tr>
                            <td style="background-color:#ffffff;padding:28px 24px 8px 24px;border:1px solid #e3e5ec;border-top:0;border-radius:0 0 4px 4px;font-family:%3$s;font-size:16px;line-height:1.65;color:#262626;">
                              %4$s
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:20px 24px 0 24px;font-family:%3$s;font-size:12px;line-height:1.6;color:#6b7b99;">
                              <p style="margin:0;">%5$s</p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(escapeHtml(title), siteUrl, FONT, body, note);
    }

    public String heading(String text) {
        return "<h1 style=\"margin:0 0 16px 0;font-size:24px;line-height:1.3;font-weight:700;color:#1a2035;\">" + text + "</h1>";
    }

    public String paragraph(String text) {
        return "<p style=\"margin:0 0 20px 0;font-size:16px;line-height:1.65;color:#262626;\">" + text + "</p>";
    }

    public String button(String label, String url) {
        return """
                <table role="presentation" cellspacing="0" cellpadding="0" border="0" style="margin:8px 0 28px 0;">
                  <tr>
                    <td style="background-color:#c48b1a;border-radius:4px;">
                      <a href="%s" style="display:inline-block;padding:13px 24px;font-size:15px;font-weight:600;color:#ffffff;text-decoration:none;">%s</a>
                    </td>
                  </tr>
                </table>
                """.formatted(url, label);
    }

    public String fallbackLink(String label, String url) {
        return "<p style=\"margin:0;font-size:13px;line-height:1.6;color:#6b7b99;word-break:break-all;\">" + label
                + " <a href=\"" + url + "\" style=\"color:#c48b1a;\">" + url + "</a></p>";
    }

    public String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
