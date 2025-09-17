package com.financial.bank.account.service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.github.javafaker.Faker;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.CharacterPredicates;
import org.apache.commons.text.RandomStringGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class BankAccountApplicationTests {

	@Test
	void contextLoads() {
		Faker faker = new Faker();

		RandomStringGenerator randomStringGenerator =
				new RandomStringGenerator.Builder()
						.withinRange('0', 'Z')
						.filteredBy(CharacterPredicates.LETTERS, CharacterPredicates.DIGITS)
						.build();
		var rete = "F";
		var ndg = "0005020104164000";
		var sesso = "M";
		var bancaDiretta = "S";

		var insert = "INSERT INTO public.bm_anagrafica (competenza, rete, codice_fiscale, codice_anagrafico, ndg, ndg_cedente, cognome, nome, intestazione_persona_giuridica, sesso, banca_diretta, banca_diretta_primo_intestatar, banca_diretta_altro_posiz_inte, trading, trading_primo_intestatario, trading_altro_posiz_intest, direct_banker, direct_banker_primo_intestatar, direct_banker_altro_posiz_inte, direct_banker_codice, direct_banker_nominativo, indirizzo, provincia, cap, citta, nazione, mail, prefisso_cellulare_anagrafico, cellulare_anagrafico, prefisso_certificato, cellulare_certificato, privacy_c1, privacy_c2, privacy_c4, privacy_c6, privacy_c3, privacy_cx, banca_telematica, promotato_bf, pb_bf, nominativo_pb_bf, promotato_spi, pb_spi, nominativo_pb_spi, promotato_iws, pb_iws, nominativo_pb_iws, bf_rfa_primo_intestatario, bf_rfa_fondi_primo_intestatari, bf_rfa_gestioni_primo_intestat, bf_rfa_titoli_primo_intestatar, bf_rfa_cc_primo_intestatario, bf_rfa_assic_primo_intestatari, bf_rfa_totale_tutte_posizioni_, spi_rfa_totale_tutte_posizioni, iws_rfa_totale_tutte_posizioni, documento, qav, anatocismo, invio_mail, codlei_stato, codlei_data_scadenza, fatcacrs_stato, fatcacrs_de_visu, w8ben_stato, w8ben_data_scadenza, flag_nk, flag_mk, bt, deceduto, data_di_nascita, tipo_consulenza, customer_id, vip) VALUES \n";

		var values = new ArrayList<>();
		for (int i=0; i <= 1000000; i++ ) {
			var value = "(" + "'" + Instant.now().toString() + "'" + ",'" + rete + "', '" + randomStringGenerator.generate(16).toUpperCase() + "', '" + randomStringGenerator.generate(12) + "', '" + ndg + "'," + null  + ", '" + faker.name().lastName().replaceAll("[^A-Za-z]", "") + "', '" + faker.name().firstName().replaceAll("[^A-Za-z]", "") + "'," + null + ", '" + sesso + "', '" + bancaDiretta + "', null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, DEFAULT, null) \n";
			values.add(value);
		}

		var query = insert + StringUtils.join(values, ',') + ";";
    try {
      FileUtils.writeStringToFile(new java.io.File("query.sql"), query, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    assertTrue(true);
	}

	@Test
	void testStudentGrades() {
		var map = new HashMap<String, List<Students>>();
		var s1 = Students.builder().name("Alice").id(101).marks(List.of(90, 85, 88)).grade("A").build();
		var s2 = Students.builder().name("Bob").id(102).marks(List.of(78, 82, 79)).grade("B").build();
		var s3 = Students.builder().name("Charlie").id(103).marks(List.of(92, 94, 91)).grade("A").build();
		var s4 = Students.builder().name("David").id(104).marks(List.of(76, 80, 75)).grade("B").build();
		var s5 = Students.builder().name("Eva").id(105).marks(List.of(88, 89, 84)).grade("A").build();
		var input = Arrays.asList(s1, s2, s3, s4, s5);
		var expected = new HashMap<String, Result>();
		expected.put("A", Result.builder().count(3).average(89.00).highest(94).lowest(84).build());
		expected.put("B", Result.builder().count(2).average(78.33).highest(82).lowest(75).build());


		for (Students students : input) {
			if (map.containsKey(students.getGrade())) {
				map.get(students.getGrade()).add(students);
			} else {
				map.put(students.getGrade(), new ArrayList<>());
				map.get(students.getGrade()).add(students);
			}
    }

		var output = new HashMap<String, Result>();
		for (Map.Entry<String, List<Students>> entry : map.entrySet()) {
			var listOfMarks = new ArrayList<Integer>();
			var count = 0;
			for (Students students: entry.getValue()) {

        listOfMarks.addAll(students.getMarks());
				++count;
			}


			var average = 0.0;
			var highest = !listOfMarks.isEmpty() ? listOfMarks.get(0) : 0;
			var lowest = !listOfMarks.isEmpty() ? listOfMarks.get(0) : 0;
			for (Integer marks: listOfMarks) {
				if (lowest > marks) lowest = marks;
				if (highest < marks) highest = marks;
				average += marks;
			}

			output.put(
					entry.getKey(),
					Result.builder()
							.count(count)
							.average(BigDecimal.valueOf(average/listOfMarks.size()).setScale(2, RoundingMode.FLOOR).doubleValue())
							.highest(highest)
							.lowest(lowest)
							.build());

		}

		assertEquals(expected, output);
	}



	@Test
	void testStudentGradesAlternative() {
		var map = new HashMap<String, List<Students>>();
		var s1 = Students.builder().name("Alice").id(101).marks(List.of(90, 85, 88)).grade("A").build();
		var s2 = Students.builder().name("Bob").id(102).marks(List.of(78, 82, 79)).grade("B").build();
		var s3 = Students.builder().name("Charlie").id(103).marks(List.of(92, 94, 91)).grade("A").build();
		var s4 = Students.builder().name("David").id(104).marks(List.of(76, 80, 75)).grade("B").build();
		var s5 = Students.builder().name("Eva").id(105).marks(List.of(88, 89, 84)).grade("A").build();
		var input = Arrays.asList(s1, s2, s3, s4, s5);
		var stats = new HashMap<String, Stats>();
		var result = new HashMap<String, Result>();
		var expected = new HashMap<String, Result>();
		expected.put("A", Result.builder().count(3).average(89.0).highest(94).lowest(84).build());
		expected.put("B", Result.builder().count(2).average(78.33).highest(82).lowest(75).build());


		for (Students student : input) {
			var resultMap = stats.getOrDefault(student.getGrade(), Stats.builder().count(0).markCount(0).totalMarks(0.0).highest(Integer.MIN_VALUE).lowest(Integer.MAX_VALUE).build());

			for (Integer mark: student.marks) {
				if (resultMap.getLowest() > mark) resultMap.setLowest(mark);
				if (resultMap.getHighest() < mark) resultMap.setHighest(mark);
				resultMap.setMarkCount(resultMap.getMarkCount() + 1);
				resultMap.setTotalMarks(resultMap.getTotalMarks() + mark);
			}
			resultMap.setCount(resultMap.getCount() + 1);
			stats.put(student.getGrade(), resultMap);
		}

		for (Map.Entry<String, Stats> entry: stats.entrySet()) {
			var grade = entry.getKey();
			var stat = entry.getValue();
			result.put(grade, Result.builder()
					.count(stat.getCount())
					.average(stat.getMarkCount() == 0 ?
							0 : BigDecimal.valueOf(stat.getTotalMarks()/stat.getMarkCount()).setScale(2, RoundingMode.FLOOR).doubleValue())
					.highest(stat.getHighest())
					.lowest(stat.getLowest())
					.build());
		}

			assertEquals(expected, result);
	}

	@Test
	void testFolderSize() {
		var fileA1 = File.builder().name("fileA1.txt").size(100).build();
		var fileA2 = File.builder().name("fileA2.txt").size(50).build();
		var fileB1 = File.builder().name("fileB1.txt").size(75).build();
		var file1 = File.builder().name("file1.txt").size(200).build();
		var file2 = File.builder().name("file2.txt").size(150).build();
		var folderA = Folder.builder().name("folderA").files(List.of(fileA1, fileA2)).subfolders(List.of()).build();
		var folderB = Folder.builder().name("folderB").files(List.of(fileB1)).subfolders(List.of()).build();
		var folder = Folder.builder()
				.name("files")
				.files(List.of(file1, file2))
				.subfolders(List.of(folderA, folderB))
				.build();
		var expected = 575;

		var result = calculateFolderSize(folder);

		assertEquals(expected, result);
	}

	private static long calculateFolderSize(Folder folder) {
		long totalSize = 0;

		// Add the sizes of all files in the current folder
		for (File file : folder.files) {
			totalSize += file.size;
		}

		// Recursively add the sizes of all subfolders
		for (Folder subfolder : folder.subfolders) {
			totalSize += calculateFolderSize(subfolder);
		}

		return totalSize;
	}

	@Builder
	@Data
	static class Students {
		private String name;
		private Integer id;
		private List<Integer> marks;
		private String grade;
	}

	@Builder
	@Data
	static class Stats {
		private Integer count;
		private Integer markCount;
		private Double totalMarks;
		private Integer highest;
		private Integer lowest;
	}

	@Builder
	@Data
	static class Result {
		private Integer count;
		private Double average;
		private Integer highest;
		private Integer lowest;
	}

	@Builder
	@Data
	static class Folder {
		private String name;
		private List<Folder> subfolders;
		private List<File> files;
	}

	@Builder
	@Data
	static class File {
		private String name;
		private long size; // Size in bytes
	}

}
