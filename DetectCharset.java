private static Charset detectCharset(Path filePath) {
        Charset[] charsetsToTry = {
                StandardCharsets.UTF_8,
                StandardCharsets.UTF_16,
                StandardCharsets.UTF_16BE,
                StandardCharsets.UTF_16LE,
                Charset.forName("Windows-1251"),
                Charset.forName("KOI8-R"),
                Charset.forName("ISO-8859-1"),
                Charset.forName("CP866"),
                Charset.forName("Windows-1252")
        };
        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] bom = new byte[4];
            int read = is.read(bom, 0, 4);

            if (read >= 2) {
                if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
                    return StandardCharsets.UTF_8;
                } else if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF) {
                    return StandardCharsets.UTF_16BE;
                } else if (bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
                    return StandardCharsets.UTF_16LE;
                }
            }
        } catch (IOException e) {
          // Игнорируем и логируем ошибку
        }
        //Если BOM не найден, пробуем определить по содержимому
        for (Charset charset : charsetsToTry) {
            try {
                // Пытаемся прочитать файл с данной кодировкой
                byte[] bytes = Files.readAllBytes(filePath);
                String content = new String(bytes, charset);

                // Проверяем, что декодирование прошло успешно
                // (нет замененных символов и не слишком много нестандартных символов)
                byte[] reencoded = content.getBytes(charset);

                // Сравниваем оригинал и перекодированный вариант
                if (Arrays.equals(bytes, reencoded)) {
                    // Дополнительная проверка на читаемость
                    if (isReadableContent(content)) {
                        return charset;
                    }
                }
            } catch (Exception e) {
                // Пробуем следующую кодировку
            }
        }

        // По умолчанию возвращаем UTF-8
        System.out.println("Кодировка не определена, используется UTF-8 по умолчанию");
        return StandardCharsets.UTF_8;
    }
