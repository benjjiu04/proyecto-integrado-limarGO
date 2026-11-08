using api_rest;

namespace Testings {
    public class TestRut {
        [Fact]
        public void TestRutValido() {

            Assert.True(Validaciones.EsRutValido("21567795-8"));
        }

        [Fact]
        public void TestRutValidoConK() {

            Assert.True(Validaciones.EsRutValido("9776154-k"));
            Assert.True(Validaciones.EsRutValido("22299747-k"));
        }

        [Fact]
        public void TestRutInvalido() {
            Assert.False(Validaciones.EsRutValido("1111111-1"));
        }
    }
}
