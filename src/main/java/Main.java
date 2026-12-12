import org.parboiled.*;
import org.parboiled.parserunners.ParseRunner;
import org.parboiled.parserunners.ReportingParseRunner;
import org.parboiled.support.ParsingResult;

public class Main {
  private static void parseCalc() {
    try {
      String input = "1+1=2";
      CalculatorParser parser = Parboiled.createParser(CalculatorParser.class);
      ParseRunner runner = new ReportingParseRunner(parser.Expression());
      ParsingResult<?> result = runner.run(input);

      Boolean matched = result.matched;
      System.out.println("Calculator Expression: " + matched);
    } catch (Exception e) {
      System.err.println("Exception Type: " + e.getClass().getName());
    }
  }

  private static void parseXSS() {
    try {
      String input = "<script sync type = 'text/javascript' src=\"http://www.evil.com\"  /></script>";
      XSSParser parser = Parboiled.createParser(XSSParser.class);
      ParseRunner runner = new ReportingParseRunner(parser.Expression());
      ParsingResult<?> result = runner.run(input);

      Boolean matched = result.matched;
      System.out.println("XSS Expression: " + matched);
    } catch (Exception e) {
      System.err.println("Exception Type: " + e.getClass().getName());
    }
  }

  public static void main(String[] args) {
    parseCalc();
    parseXSS();
  }
}
