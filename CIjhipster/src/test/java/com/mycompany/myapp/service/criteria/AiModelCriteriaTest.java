package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AiModelCriteriaTest {

    @Test
    void newAiModelCriteriaHasAllFiltersNullTest() {
        var aiModelCriteria = new AiModelCriteria();
        assertThat(aiModelCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void aiModelCriteriaFluentMethodsCreatesFiltersTest() {
        var aiModelCriteria = new AiModelCriteria();

        setAllFilters(aiModelCriteria);

        assertThat(aiModelCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void aiModelCriteriaCopyCreatesNullFilterTest() {
        var aiModelCriteria = new AiModelCriteria();
        var copy = aiModelCriteria.copy();

        assertThat(aiModelCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(aiModelCriteria)
        );
    }

    @Test
    void aiModelCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var aiModelCriteria = new AiModelCriteria();
        setAllFilters(aiModelCriteria);

        var copy = aiModelCriteria.copy();

        assertThat(aiModelCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(aiModelCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var aiModelCriteria = new AiModelCriteria();

        assertThat(aiModelCriteria).hasToString("AiModelCriteria{}");
    }

    private static void setAllFilters(AiModelCriteria aiModelCriteria) {
        aiModelCriteria.id();
        aiModelCriteria.provider();
        aiModelCriteria.modelName();
        aiModelCriteria.isActive();
        aiModelCriteria.distinct();
    }

    private static Condition<AiModelCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getProvider()) &&
                condition.apply(criteria.getModelName()) &&
                condition.apply(criteria.getIsActive()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AiModelCriteria> copyFiltersAre(AiModelCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getProvider(), copy.getProvider()) &&
                condition.apply(criteria.getModelName(), copy.getModelName()) &&
                condition.apply(criteria.getIsActive(), copy.getIsActive()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
