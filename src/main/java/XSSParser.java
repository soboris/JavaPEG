import org.parboiled.BaseParser;
import org.parboiled.Rule;
import org.parboiled.annotations.BuildParseTree;

@BuildParseTree
public class XSSParser extends BaseParser<Object> {
    Rule Alphanumeric() {
        return FirstOf(
                CharRange('a', 'z'),
                CharRange('A', 'Z'),
                CharRange('0', '9'),
                AnyOf("_"));
    }

    Rule AlphaString() {
        return OneOrMore(Alphanumeric());
    }

    Rule Space() {
        return AnyOf(" \t");
    }

    Rule WhiteSpace() {
        return OneOrMore(Space());
    }

    Rule OpenTag() {
        return FirstOf(
                AnyOf("<"),
                String("%3C"),
                String("%3c"));
    }

    Rule CloseTag() {
        return FirstOf(
                AnyOf(">"),
                String("%3E"),
                String("%3e"));
    }

    Rule Closing() {
        return Sequence(
                Optional(WhiteSpace()),
                FirstOf(
                        AnyOf("/"),
                        String("%2F"),
                        String("%2f")));
    }

    Rule Quote() {
        return FirstOf(
                AnyOf("\"'"),
                String("%22"),
                String("%27"));
    }

    Rule Equal() {
        return FirstOf(
                AnyOf("="),
                String("%3A"),
                String("%3a"));
    }

    Rule AttributeValue() {
        return OneOrMore(Sequence(AlphaString(), ZeroOrMore(AnyOf("%.:@/+_-"))));
    }

    Rule TagAttribute() {
        return Sequence(
                WhiteSpace(),
                AlphaString(),
                Optional(
                        Sequence(
                                ZeroOrMore(WhiteSpace()),
                                Equal(),
                                ZeroOrMore(WhiteSpace()),
                                Quote(),
                                ZeroOrMore(WhiteSpace()),
                                AttributeValue(),
                                ZeroOrMore(WhiteSpace()),
                                Quote())));
    }

    Rule Ss() {
        return AnyOf("Ss");
    }

    Rule Cc() {
        return AnyOf("Cc");
    }

    Rule Rr() {
        return AnyOf("Rr");
    }

    Rule Ii() {
        return AnyOf("Ii");
    }

    Rule Pp() {
        return AnyOf("Pp");
    }

    Rule Tt() {
        return AnyOf("Tt");
    }

    Rule Script() {
        return Sequence(Ss(), Cc(), Rr(), Ii(), Pp(), Tt());
    }

    Rule ScriptTag() {
        return Sequence(
                OpenTag(),
                Script(),
                ZeroOrMore(TagAttribute()),
                ZeroOrMore(Closing()),
                ZeroOrMore(WhiteSpace()),
                CloseTag());
    }

    Rule ScriptClose() {
        return Sequence(
                OpenTag(),
                Closing(),
                Script(),
                ZeroOrMore(WhiteSpace()),
                CloseTag());
    }

    Rule NoScript() {
        return OneOrMore(TestNot(ScriptTag()), ANY);
    }

    Rule NoScriptClose() {
        return OneOrMore(TestNot(ScriptClose()), ANY);
    }

    Rule Expression() {
        return Sequence(
                ZeroOrMore(NoScript()),
                OneOrMore(
                        Sequence(
                                ScriptTag(),
                                ZeroOrMore(
                                        Sequence(
                                                ZeroOrMore(NoScriptClose()),
                                                ScriptClose())))),
                ZeroOrMore(ANY),
                EOI);
    }
}
