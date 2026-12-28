package org.mule.extension.vectors.internal.helper.metadata;

import static org.assertj.core.api.Assertions.*;

import java.util.Map;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.store.embedding.filter.Filter;
import org.junit.jupiter.api.Test;

class MetadataFilterHelperTest {

  @Test
  void fromExpression_shouldParseSimpleEquality() {
    Filter filter = MetadataFilterHelper.fromExpression("foo = 'bar'");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsEqualTo").contains("foo").contains("bar");
  }

  @Test
  void fromExpression_shouldParseSimpleInequality() {
    Filter filter = MetadataFilterHelper.fromExpression("foo != 'baz'");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsNotEqualTo").contains("foo").contains("baz");
  }

  @Test
  void fromExpression_shouldParseNumericComparison() {
    Filter filter = MetadataFilterHelper.fromExpression("num > 10");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsGreaterThan").contains("num").contains("10");
  }

  @Test
  void fromExpression_shouldParseContainsFunction() {
    Filter filter = MetadataFilterHelper.fromExpression("CONTAINS(foo, 'bar')");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("ContainsString").contains("foo").contains("bar");
  }

  @Test
  void fromExpression_shouldParseAndOrComposite() {
    Filter filter = MetadataFilterHelper.fromExpression("foo = 'bar' AND num > 5");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("And").contains("IsEqualTo").contains("IsGreaterThan");
  }

  @Test
  void fromExpression_shouldParseParentheses() {
    Filter filter = MetadataFilterHelper.fromExpression("(foo = 'bar' OR num < 3)");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("Or").contains("IsEqualTo").contains("IsLessThan");
  }

  @Test
  void fromExpression_shouldThrowOnNullOrEmpty() {
    assertThatThrownBy(() -> MetadataFilterHelper.fromExpression(null))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> MetadataFilterHelper.fromExpression("   "))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void fromExpression_shouldThrowOnInvalidSyntax() {
    assertThatThrownBy(() -> MetadataFilterHelper.fromExpression("foo === 'bar'"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Unsupported operator");
    assertThatThrownBy(() -> MetadataFilterHelper.fromExpression("foo ="))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void fromExpression_greaterThanOrEqual() {
    Filter filter = MetadataFilterHelper.fromExpression("score >= 50");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsGreaterThanOrEqualTo");
  }

  @Test
  void fromExpression_lessThan() {
    Filter filter = MetadataFilterHelper.fromExpression("age < 30");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsLessThan");
  }

  @Test
  void fromExpression_lessThanOrEqual() {
    Filter filter = MetadataFilterHelper.fromExpression("price <= 100.5");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsLessThanOrEqualTo");
  }

  @Test
  void fromExpression_multipleAndConditions() {
    Filter filter = MetadataFilterHelper.fromExpression("a = 'x' AND b = 'y' AND c = 'z'");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("And");
  }

  @Test
  void fromExpression_multipleOrConditions() {
    Filter filter = MetadataFilterHelper.fromExpression("a = 'x' OR b = 'y' OR c = 'z'");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("Or");
  }

  @Test
  void fromExpression_nestedParentheses() {
    Filter filter = MetadataFilterHelper.fromExpression("(a = 'x' AND b = 'y') OR (c = 'z')");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("Or");
  }

  @Test
  void fromExpression_doubleNestedParentheses() {
    Filter filter = MetadataFilterHelper.fromExpression("((a = 'x'))");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsEqualTo");
  }

  @Test
  void fromExpression_containsWithDoubleQuotes() {
    Filter filter = MetadataFilterHelper.fromExpression("CONTAINS(name, \"hello\")");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("ContainsString");
  }

  @Test
  void fromExpression_numericDoubleValue() {
    Filter filter = MetadataFilterHelper.fromExpression("score = 3.14");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("IsEqualTo");
  }

  @Test
  void fromExpression_negativeNumber() {
    Filter filter = MetadataFilterHelper.fromExpression("temp > -5");
    assertThat(filter).isNotNull();
  }

  @Test
  void fromExpression_stringValueWithDoubleQuotes() {
    Filter filter = MetadataFilterHelper.fromExpression("name = \"John\"");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("John");
  }

  @Test
  void fromExpression_throwsOnMixedAndOr() {
    assertThatThrownBy(() -> MetadataFilterHelper.fromExpression("a = 'x' AND b = 'y' OR c = 'z'"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Mixed AND/OR");
  }

  @Test
  void fromExpression_throwsOnMismatchedParentheses() {
    assertThatThrownBy(() -> MetadataFilterHelper.fromExpression("(a = 'x'"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("parentheses");
  }

  @Test
  void fromExpression_throwsOnExtraClosingParenthesis() {
    assertThatThrownBy(() -> MetadataFilterHelper.fromExpression("a = 'x')"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void fromExpression_longIntegerValue() {
    Filter filter = MetadataFilterHelper.fromExpression("count = 9999999999");
    assertThat(filter).isNotNull();
  }

  @Test
  void fromExpression_equalityWithUnquotedStringValue() {
    Filter filter = MetadataFilterHelper.fromExpression("status = active");
    assertThat(filter).isNotNull();
  }

  @Test
  void fromExpression_complexNestedExpression() {
    Filter filter = MetadataFilterHelper.fromExpression("(a = 1 AND b = 2) OR (c = 3 AND d = 4)");
    assertThat(filter).isNotNull();
    assertThat(filter.toString()).contains("Or").contains("And");
  }

  // The tests below check which metadata a filter matches, not only how it prints.

  private static boolean matches(String expression, Map<String, Object> metadata) {
    return MetadataFilterHelper.fromExpression(expression).test(Metadata.from(metadata));
  }

  @Test
  void fromExpression_andAppliesEveryCondition() {
    String expression = "groupId = 'g1' AND assetId = 'customer-api'";
    assertThat(matches(expression, Map.of("groupId", "g1", "assetId", "customer-api"))).isTrue();
    assertThat(matches(expression, Map.of("groupId", "g1", "assetId", "other-api"))).isFalse();
  }

  @Test
  void fromExpression_orAppliesEveryCondition() {
    String expression = "a = 'x' OR b = 'y' OR c = 'z'";
    assertThat(matches(expression, Map.of("b", "y"))).isTrue();
    assertThat(matches(expression, Map.of("c", "z"))).isTrue();
    assertThat(matches(expression, Map.of("c", "x"))).isFalse();
  }

  @Test
  void fromExpression_notEqualAfterAndExcludesTheRecord() {
    // Used by [Store] Remove: a wrong field name here selects records the condition excludes.
    String expression = "company = 'NVDA' AND status != 'active'";
    assertThat(matches(expression, Map.of("company", "NVDA", "status", "expired"))).isTrue();
    assertThat(matches(expression, Map.of("company", "NVDA", "status", "active"))).isFalse();
  }

  @Test
  void fromExpression_quotedNumberIsComparedAsString() {
    assertThat(matches("fiscal_year = '2026'", Map.of("fiscal_year", "2026"))).isTrue();
    assertThat(matches("fiscal_year = \"2026\"", Map.of("fiscal_year", "2026"))).isTrue();
    assertThat(matches("version != '1.10'", Map.of("version", "1.10"))).isFalse();
    assertThat(matches("company = 'NVDA' AND fiscal_year = '2026'", Map.of("company", "NVDA", "fiscal_year", "2026"))).isTrue();
  }

  @Test
  void fromExpression_unquotedNumberIsComparedAsNumber() {
    assertThat(matches("fiscal_year = 2026", Map.of("fiscal_year", 2026))).isTrue();
    assertThat(matches("score >= 0.5", Map.of("score", 0.75))).isTrue();
  }

  @Test
  void fromExpression_containsKeepsQuotedNumberUnchanged() {
    assertThat(matches("CONTAINS(part_number, '007')", Map.of("part_number", "A-007-B"))).isTrue();
    assertThat(matches("CONTAINS(part_number, '007')", Map.of("part_number", "A-7-B"))).isFalse();
  }

  @Test
  void fromExpression_operatorWordInsideQuotesDoesNotChangeTheLogic() {
    String and = "title = 'Terms or Conditions' AND tenant = 't1'";
    assertThat(matches(and, Map.of("title", "Terms or Conditions", "tenant", "t1"))).isTrue();
    assertThat(matches(and, Map.of("title", "Terms or Conditions", "tenant", "t2"))).isFalse();

    String or = "title = 'Research and Development' OR tenant = 't1'";
    assertThat(matches(or, Map.of("title", "Something else", "tenant", "t1"))).isTrue();
  }

  @Test
  void fromExpression_parenthesesInsideQuotesAreIgnored() {
    assertThat(matches("(file_name = 'a).pdf' AND tenant = 't1')", Map.of("file_name", "a).pdf", "tenant", "t1"))).isTrue();
    assertThat(matches("file_name = 'a(.pdf' AND tenant = 't1'", Map.of("file_name", "a(.pdf", "tenant", "t2"))).isFalse();
  }
}
