package com.grioteproject.platform.depot.api;

import com.grioteproject.platform.depot.api.dto.ProofResponse;
import com.grioteproject.platform.depot.application.DepotProofService;
import com.grioteproject.platform.depot.application.ProofDownload;
import com.grioteproject.platform.depot.domain.model.ProofKind;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.security.CurrentAccount;
import com.grioteproject.platform.shared.web.FormFields;
import com.grioteproject.platform.storage.api.Uploads;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** The identity papers and other proofs of a depot. Every route needs a sign-in, none is public. */
@RestController
@RequestMapping("/api/depots/{depotId}/proofs")
public class DepotProofController {

    private final DepotProofService proofs;

    DepotProofController(DepotProofService proofs) {
        this.proofs = proofs;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ProofResponse add(@PathVariable Long depotId,
                             @RequestParam(required = false) String kind,
                             @RequestParam(required = false) String consent,
                             @RequestPart(name = "proof", required = false) MultipartFile proof,
                             Authentication authentication) {
        return ProofResponse.of(proofs.add(CurrentAccount.viewer(authentication), depotId,
                FormFields.choice(kind, ProofKind.class, "kind"), Uploads.of(proof),
                Boolean.TRUE.equals(FormFields.bool(consent, "consent"))));
    }

    @GetMapping
    public List<ProofResponse> list(@PathVariable Long depotId, Authentication authentication) {
        return proofs.list(CurrentAccount.viewer(authentication), depotId).stream().map(ProofResponse::of).toList();
    }

    @DeleteMapping("/{proofId}")
    public MessageResponse remove(@PathVariable Long depotId, @PathVariable Long proofId, Authentication authentication) {
        proofs.remove(CurrentAccount.viewer(authentication), depotId, proofId);
        return new MessageResponse("Justificatif supprimé avec succès.");
    }

    @GetMapping("/{proofId}/download")
    public void download(@PathVariable Long depotId, @PathVariable Long proofId, Authentication authentication,
                         HttpServletResponse response) throws IOException {
        ProofDownload file = proofs.requireDownload(CurrentAccount.viewer(authentication), depotId, proofId);
        response.setContentType(file.contentType() != null ? file.contentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setContentLengthLong(file.size());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(file.filename(), StandardCharsets.UTF_8).build().toString());
        // A proof must never sit in a shared cache or be sniffed into something executable.
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        try (InputStream in = file.content(); var out = response.getOutputStream()) {
            in.transferTo(out);
        }
    }
}
