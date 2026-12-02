package com.grioteproject.platform.member.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberProfileTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);

    private MemberProfile profile() {
        return MemberProfile.builder().accountId(1L).bio("Hello").country("Cameroun")
                .linkedinUrl("https://linkedin.com/in/awa").build();
    }

    @Test
    @DisplayName("a null field stays as it is and a given one is trimmed and kept")
    void appliesOnlyWhatIsGiven() {
        MemberProfile profile = profile();

        profile.apply(new ProfileChanges(null, LocalDate.of(1995, 4, 2), null, " https://github.com/awa ", null, null), TODAY);

        assertThat(profile.getBio()).isEqualTo("Hello");
        assertThat(profile.getDateOfBirth()).isEqualTo(LocalDate.of(1995, 4, 2));
        assertThat(profile.getGithubUrl()).isEqualTo("https://github.com/awa");
        assertThat(profile.getLinkedinUrl()).isEqualTo("https://linkedin.com/in/awa");
    }

    @Test
    @DisplayName("a blank text clears the field")
    void blankClears() {
        MemberProfile profile = profile();

        profile.apply(new ProfileChanges(" ", null, "", null, null, ""), TODAY);

        assertThat(profile.getBio()).isNull();
        assertThat(profile.getLinkedinUrl()).isNull();
        assertThat(profile.getCountry()).isNull();
    }

    @Test
    @DisplayName("a link must be a web address, and a refused value changes nothing")
    void refusesABadLinkWithoutPartialChanges() {
        MemberProfile profile = profile();

        assertThatThrownBy(() -> profile.apply(new ProfileChanges("New bio", null, null, "javascript:alert(1)", null, null), TODAY))
                .isInstanceOf(BadRequestException.class).hasMessage("URL GitHub invalide.");
        assertThatThrownBy(() -> profile.apply(new ProfileChanges(null, null, "not a url", null, null, null), TODAY))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> profile.apply(new ProfileChanges(null, null, null, null, "ftp://example.com", null), TODAY))
                .isInstanceOf(BadRequestException.class);

        assertThat(profile.getBio()).isEqualTo("Hello");
    }

    @Test
    @DisplayName("a birth date cannot be in the future or more than 120 years ago")
    void checksTheBirthDate() {
        MemberProfile profile = profile();

        assertThatThrownBy(() -> profile.apply(new ProfileChanges(null, TODAY.plusDays(1), null, null, null, null), TODAY))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> profile.apply(new ProfileChanges(null, TODAY.minusYears(121), null, null, null, null), TODAY))
                .isInstanceOf(BadRequestException.class);
        profile.apply(new ProfileChanges(null, TODAY, null, null, null, null), TODAY);
        assertThat(profile.getDateOfBirth()).isEqualTo(TODAY);
    }
}
