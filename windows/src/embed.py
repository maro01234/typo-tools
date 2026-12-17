from pathlib import Path
import json
lines=Path('dictionary.txt').read_text(encoding='utf8').splitlines()
assert len(lines)==65102
Path('dictionary.inc').write_text(''.join(json.dumps(x+'\n',ensure_ascii=False)+'\n' for x in lines),encoding='utf8')
