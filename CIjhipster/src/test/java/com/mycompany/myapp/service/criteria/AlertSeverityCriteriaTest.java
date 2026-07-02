package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AlertSeverityCriteriaTest {

    @Test
    void newAlertSeverityCriteriaHasAllFiltersNullTest() {
        var alertSeverityCriteria = new AlertSeverityCriteria();
        assertThat(alertSeverityCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void alertSeverityCriteriaFluentMethodsCreatesFiltersTest() {
        var alertSeverityCriteria = new AlertSeverityCriteria();

        setAllFilters(alertSeverityCriteria);

        assertThat(alertSeverityCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void alertSeverityCriteriaCopyCreatesNullFilterTest() {
        var alertSeverityCriteria = new AlertSeverityCriteria();
        var copy = alertSeverityCriteria.copy();

        assertThat(alertSeverityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(alertSeverityCriteria)
        );
    }

    @Test
    void alertSeverityCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var alertSeverityCriteria = new AlertSeverityCriteria();
        setAllFilters(alertSeverityCriteria);

        var copy = alertSeverityCriteria.copy();

        assertThat(alertSeverityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(alertSeverityCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var alertSeverityCriteria = new AlertSeverityCriteria();

        assertThat(alertSeverityCriteria).hasToString("AlertSeverityCriteria{}");
    }

    private static void setAllFilters(AlertSeverityCriteria alertSeverityCriteria) {
        alertSeverityCriteria.id();
        alertSeverityCriteria.code();
        alertSeverityCriteria.name();
        alertSeverityCriteria.distinct();
    }

    private static Condition<AlertSeverityCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AlertSeverityCriteria> copyFiltersAre(
        AlertSeverityCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCode(), copy.getCode()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
