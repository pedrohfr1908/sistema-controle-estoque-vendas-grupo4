package com.comercio.estoque.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PersistenciaJsonUtil {
    private static final String DIRETORIO_DADOS = "dados";
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static <T> void salvarLista(String nomeArquivo, List<T> lista) {
        try {
            Files.createDirectories(Path.of(DIRETORIO_DADOS));
            File arquivo = Path.of(DIRETORIO_DADOS, nomeArquivo).toFile();
            mapper.writeValue(arquivo, lista);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao persistir dados em " + nomeArquivo, e);
        }
    }

    public static <T> List<T> carregarLista(String nomeArquivo, TypeReference<List<T>> typeReference) {
        File arquivo = Path.of(DIRETORIO_DADOS, nomeArquivo).toFile();
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }
        try {
            return mapper.readValue(arquivo, typeReference);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
}
