package org.xtext.example.udb.parser.antlr;

import java.util.StringJoiner;

import org.eclipse.xtext.AbstractElement;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.Group;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.ParserRule;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.diagnostics.Diagnostic;
import org.eclipse.xtext.nodemodel.SyntaxErrorMessage;
import org.eclipse.xtext.parser.antlr.SyntaxErrorMessageProvider;

public class UdbSyntaxErrorMessageProvider extends SyntaxErrorMessageProvider {

	@Override
	public SyntaxErrorMessage getSyntaxErrorMessage(IParserErrorContext context) {
		if (!(context instanceof IUnorderedGroupErrorContext group)) {
			return super.getSyntaxErrorMessage(context);
		}
		var missing = group.getMissingMandatoryElements();
		if (missing.isEmpty()) {
			return super.getSyntaxErrorMessage(context);
		}

		var fields = new StringJoiner(", ");
		for (var element : missing) {
			String key = fieldKey(element);
			if (key == null) {
				return super.getSyntaxErrorMessage(context);
			}
			fields.add("'" + key + "'");
		}
		String prefix = missing.size() == 1 ? "Missing required field " : "Missing required fields ";
		return new SyntaxErrorMessage(prefix + fields + ".", Diagnostic.SYNTAX_DIAGNOSTIC);
	}

	private String fieldKey(AbstractElement element) {
		if (element instanceof Assignment assignment
				&& assignment.getTerminal() instanceof RuleCall call
				&& call.getRule() instanceof ParserRule rule
				&& rule.getAlternatives() instanceof Group group
				&& group.getElements().size() >= 2
				&& group.getElements().get(0) instanceof Keyword key
				&& group.getElements().get(1) instanceof Keyword colon
				&& ":".equals(colon.getValue())) {
			return key.getValue();
		}
		return null;
	}
}
