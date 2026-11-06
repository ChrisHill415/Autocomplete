import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HashListAutocomplete implements Autocompletor {

    private static final int MAX_PREFIX = 10;
    private Map<String, List<Term>> myMap;
    private int mySize;

    public HashListAutocomplete(String[] terms, double[] weights) {
    
        
        if (terms == null || weights == null) {
			throw new NullPointerException("One or more arguments null");
		}
		myMap = new HashMap<>();
        mySize = 0;
		initialize(terms,weights);
    }

    @Override
    public List<Term> topMatches(String prefix, int k) {
        if(prefix.length() > MAX_PREFIX)
            prefix = prefix.substring(0,MAX_PREFIX);

        List<Term> all = myMap.get(prefix);
        if(all == null) return new ArrayList<>();
        return all.subList(0, Math.min(k, all.size()));
    }

    @Override
    public void initialize(String[] terms, double[] weights) {
        myMap = new HashMap<>();
        if (terms.length != weights.length) {
            throw new IllegalArgumentException("terms and weights are not the same length");
}
        for(int i = 0; i < terms.length; i++) {

            String s = terms[i];
            Term t = new Term(s,weights[i]);
            for(int a = 0; a <= Math.min(MAX_PREFIX, s.length());a++)
            {
                String start = s.substring(0,a);
                if(!myMap.containsKey(start))
                {
                    myMap.put(start,new ArrayList<>());
                }
                myMap.get(start).add(t);

            }
        }
        for(String key : myMap.keySet())
        {
            Collections.sort(myMap.get(key), Comparator.comparing(Term::getWeight).reversed());
        }
        
    }

    @Override
    public int sizeInBytes() {
        if (mySize == 0) {
			
			for(String s : myMap.keySet()) {
			    mySize += BYTES_PER_CHAR * s.length();
                for(Term t : myMap.get(s))
                    {
                         mySize += BYTES_PER_CHAR * t.getWord().length() + BYTES_PER_DOUBLE;
                    }	
			}
		}
		return mySize;
    }  
}

