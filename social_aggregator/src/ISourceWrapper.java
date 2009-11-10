import java.util.Date;
import java.util.List;

/**
 * 
 */

/**
 * @author mark
 *
 */
public interface ISourceWrapper {
	List<Item> getAll() throws Exception;
	List<Item> getAll(Date since) throws Exception;
}
