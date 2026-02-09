const truncateText = (text: string, maxLength: number): string => {
  if (text.length < maxLength) {
    return text;
  }

  return text.slice(0, maxLength) + "...";
};

const truncateFileName = (fileName: string, maxLength: number): string => {
  const dotIndex = fileName.lastIndexOf("."); // Находит последний индекс необходимого символа

  // Если текст без типа файла
  if (dotIndex === -1) {
    return truncateText(fileName, maxLength);
  }

  const name = fileName.slice(0, dotIndex); // часть до точки (например, "max_payne_something_long").
  const ext = fileName.slice(dotIndex); // часть после точки (например, ".mp3").

  if (name.length < maxLength) {
    return fileName;
  }

  return fileName.slice(0, maxLength) + "..." + ext;
};

export { truncateText, truncateFileName };
