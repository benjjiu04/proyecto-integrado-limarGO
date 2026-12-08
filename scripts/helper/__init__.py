from dataclasses import dataclass

type Void = None

headers = {
  "Accept": "application/json",
  "Content-Type": "application/json"
}

@dataclass
class TokensWeb():

  json_web_token: str
  refres_token: str
