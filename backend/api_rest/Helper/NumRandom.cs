using System;
using System.Runtime.InteropServices;
using System.Security.Cryptography;
namespace api_rest.Helper {

  public ref struct RandomNums(ref Span<byte> byteBuffer) {
    private Span<byte> ByteBuffer { get; set; } = byteBuffer;


    public readonly string RandomChars() {

      RandomNumberGenerator RNG = RandomNumberGenerator.Create();
      RNG.GetBytes(this.ByteBuffer);

      //convierte los bytes a caracteres segun su valor en Base64.
      return Convert.ToBase64String(this.ByteBuffer);
    }
  }

}