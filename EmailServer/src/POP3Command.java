/**
 * Structure for an SMTP command received from the client as command type and (maybe) arguments.
 * @author dallas
 * derivation based on Mark's SMTPCommand
 */
public class POP3Command {
	
	public enum Type {QUIT, USER, PASS, STAT, LIST, RETR, DELE, NOOP, RSET, ERROR};
	protected Type commandType;		  //which command was called
	protected String args;			  //arguments to command
	protected String[] tokens = null; //tokens of the args
	
	@SuppressWarnings("unused")
	private POP3Command(){}
	
	/**
	 * Construct a new command with the specified type and arguments string.
	 * @param type Type of command.
	 * @param args Arguments to the command.
	 */
	POP3Command(Type type, String args){
		this.commandType = type;
		this.args = args;
	}
	
	/**
	 * Parse the string for known commands, ignores case.
	 * @param command The string containing a single command.
	 * @return The type of command recognized.
	 */
	public static Type getCommandType(String command){
		command = command.toLowerCase();
		if (command.contains("quit"))
			return Type.QUIT;
		else if (command.contains("user"))
			return Type.USER;
		else if (command.contains("pass"))
			return Type.PASS;
		else if (command.contains("stat"))
			return Type.STAT;
		else if (command.contains("list"))
			return Type.LIST;
		else if (command.contains("retr"))
			return Type.RETR;
		else if (command.contains("dele"))
			return Type.DELE;
		else if (command.contains("noop"))
			return Type.NOOP;
		else if (command.contains("rset"))
			return Type.RSET;
		else
			return Type.ERROR;
	}
	
	/**
	 * Get the string representation of a command type.
	 * @param commandType The command type to convert.
	 * @return String representation of commandType.
	 */
	public static String getCommandTypeAsString(Type commandType){
		return commandType.toString();
	}
	
	/**
	 * Parse input string by spaces. Determines command type and if applicable, arguments.
	 * @param input An input string with a command and possible arguments.
	 * @return A POP3Command structure.
	 */
	public static POP3Command parseCommand(String input){
		int space = input.indexOf(' ');
		if (space > 0){
			String tokens[] = input.split(" ");
			return new POP3Command(POP3Command.getCommandType(tokens[0]), input.substring(space+1));
		}
		return new POP3Command(POP3Command.getCommandType(input), "");
	}
	
	/**
	 * @return True if the command type is not ERROR.
	 */
	public boolean valid(){
		return this.commandType != Type.ERROR;
	}
	
	/**
	 * @return True if the length of the string of arguments is nonzero.
	 */
	public boolean hasArguments(){
		return this.args.length() > 0;
	}
	
	/**
	 * @return the commandType
	 */
	public Type getCommandType() {
		return commandType;
	}

	/**
	 * @return the args
	 */
	public String getArguments() {
		return args;
	}
	
	/**
	 * Get the specified tokenized argument.
	 * @param index An index between 0 and numberOfArguments.
	 * @return Empty string if invalid index or the token at the specified index.
	 */
	public String getArgument(int index){
		if (index >= 0 && index < this.numberOfArguments()){
			return this.tokens[index];
		}
		else return "";
	}
	
	/**
	 * @return The number of arguments based on tokenization by the space character.
	 */
	public int numberOfArguments(){
		if (this.tokens == null)
			tokens = this.args.split(" ");
		return tokens.length;
	}

}
