package com.grioteproject.platform.shared.web;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FormFieldsTest {

    @Test
    @DisplayName("an id is a number, and absent or blank means none")
    void ids() {
        assertThat(FormFields.id(null, "x")).isNull();
        assertThat(FormFields.id(" ", "x")).isNull();
        assertThat(FormFields.id(" 12 ", "x")).isEqualTo(12L);
        assertThatThrownBy(() -> FormFields.id("abc", "category_id")).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("category_id");
    }

    @Test
    @DisplayName("a list of ids is a JSON array or comma separated; absent is not given, empty is an empty list")
    void idList() {
        assertThat(FormFields.ids(null)).isNull();
        assertThat(FormFields.ids("")).isEmpty();
        assertThat(FormFields.ids("[1, \"2\"]")).containsExactly(1L, 2L);
        assertThat(FormFields.ids("3,4")).isEqualTo(List.of(3L, 4L));
        assertThatThrownBy(() -> FormFields.ids("[1,")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> FormFields.ids("[\"a\"]")).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("a choice is read case-insensitively from any enum, absent is not given, an unknown one names its field")
    void choice() {
        assertThat(FormFields.choice(null, ReviewStatus.class, "x")).isNull();
        assertThat(FormFields.choice(" ", ReviewStatus.class, "x")).isNull();
        assertThat(FormFields.choice(" published ", ReviewStatus.class, "x")).isEqualTo(ReviewStatus.PUBLISHED);
        assertThatThrownBy(() -> FormFields.choice("done", ReviewStatus.class, "level"))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("level");
    }

    @Test
    @DisplayName("a status is read case-insensitively, an unknown one is refused")
    void status() {
        assertThat(FormFields.status(null)).isNull();
        assertThat(FormFields.status("pending")).isEqualTo(ReviewStatus.PENDING);
        assertThatThrownBy(() -> FormFields.status("done")).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("a boolean is true or false, nothing else")
    void bool() {
        assertThat(FormFields.bool(null, "x")).isNull();
        assertThat(FormFields.bool("TRUE", "x")).isTrue();
        assertThat(FormFields.bool("false", "x")).isFalse();
        assertThatThrownBy(() -> FormFields.bool("yes", "is_featured")).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("a small integer must fit a SMALLINT column")
    void smallInt() {
        assertThat(FormFields.smallInt("", "x")).isNull();
        assertThat(FormFields.smallInt("-5", "x")).isEqualTo(-5);
        assertThat(FormFields.smallInt("32767", "x")).isEqualTo(32767);
        assertThatThrownBy(() -> FormFields.smallInt("32768", "priority")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> FormFields.smallInt("1.5", "priority")).isInstanceOf(BadRequestException.class);
    }
}
