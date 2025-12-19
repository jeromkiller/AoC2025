package Day11;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class day11 {
    public static class server {
        String name;
        List<String> links;

        public server(String name) {
            this.name = name;
            this.links = new ArrayList<>();
        }

        public server(String name, List<String> links) {
            this.name = name;
            this.links = links;
        }

        public void addLink(String link) {
            links.add(link);
        }

        public void addLinks(List<String> links) {
            this.links.addAll(links);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            server server = (server) o;
            return Objects.equals(name, server.name);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(name);
        }
    }

    public static long countPaths(HashMap<String, server> servers, String start, String goal) {
        return visitPath(servers, start, goal, new HashMap<>());
    }

    private static long visitPath(HashMap<String, server> servers, String visit, String goal, HashMap<String, Long> visited) {
        if(visited.containsKey(visit)) {
            return visited.get(visit);
        }

        if(visit.equals(goal)) {
            return 1;
        }

        long outs = 0;
        for(String link : servers.get(visit).links) {
            outs += visitPath(servers, link, goal, visited);
        }

        visited.put(visit, outs);

        // on backtrack put the passes variable back
        return outs;
    }

    public static HashMap<String, server> readInput(String filePath) {
        HashMap<String, server> serverMapping = new HashMap<>();
        serverMapping.put("out", new server("out"));

        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);

            while(reader.hasNext()) {
                final String newLine = reader.nextLine();
                String[] parts = newLine.replace(":", "").split(" ");
                List<String> links = new ArrayList<>(parts.length - 1);
                for(String s : parts) {
                    if(s.equals(parts[0])) {
                        continue;
                    }
                    links.add(s);
                }
                serverMapping.put(parts[0], new server(parts[0], links));
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }
        return serverMapping;
    }

    static long Star2(HashMap<String, server> servers) {
        // see if we can get from dac to fft, and vice versa
        final long dac_fft = countPaths(servers, "dac", "fft");
        final long fft_dac = countPaths(servers, "fft", "dac");

        if(dac_fft > 0) {
            final long svr_dac = countPaths(servers, "svr", "fft");
            final long fft_out = countPaths(servers, "svr", "fft");
            return svr_dac * dac_fft * fft_out;
        } else {
            long dac_out = countPaths(servers, "dac", "out");
            long svr_ttf = countPaths(servers, "svr", "fft");
            return svr_ttf * fft_dac * dac_out;
        }
    }

    static void main() {
        HashMap<String, server> servers = readInput("src/Day11/Input.txt");

        long star1 = countPaths(servers, "you", "out");
        System.out.println("Star1: " + star1);

        long star2 = Star2(servers);
        System.out.println("Star2: " + star2);
    }
}
