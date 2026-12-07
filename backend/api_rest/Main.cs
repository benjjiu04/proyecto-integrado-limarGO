using api_rest.Helper;

namespace api_rest {
  public class MainApp {

    public static void Main() {

      Span<byte> buff = stackalloc byte[80];
      RandomNums randomNums = new(ref buff);
      string chars = randomNums.RandomChars();

      Console.WriteLine(chars);
    }
  }
}
