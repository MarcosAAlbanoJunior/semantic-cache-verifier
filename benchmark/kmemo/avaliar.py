"""Linha de base com o Kmemo (porta Python, mesmos veredictos da biblioteca Kotlin).

Imprime linhas da mesma tabela do benchmark Java. Uso, da raiz do repo:

    python3 -m venv benchmark/kmemo/.venv
    benchmark/kmemo/.venv/bin/pip install -r benchmark/kmemo/requirements.txt
    benchmark/kmemo/.venv/bin/python benchmark/kmemo/avaliar.py [--teste-final] [--sem-cabecalho]
"""
import json
import sys
from collections import Counter
from pathlib import Path

from kmemo import Guards, Vocabulary

AQUI = Path(__file__).parent
DADOS = AQUI.parent / "dados"
CATEGORIAS = ["negacao", "tempo", "acao_oposta", "numero_data", "troca_termo"]


def ler(arquivo):
    with open(DADOS / arquivo, encoding="utf-8") as f:
        return [json.loads(linha) for linha in f if linha.strip()]


def linha(nome, guards, pares):
    erros, total, mantidas, positivos = Counter(), Counter(), 0, 0
    for p in pares:
        ida, volta = guards.allows(p["a"], p["b"]), guards.allows(p["b"], p["a"])
        if p["reaproveitar"]:
            positivos += 1
            mantidas += ida and volta
        else:
            total[p["categoria"]] += 1
            erros[p["categoria"]] += ida or volta
    cats = " | ".join(f"{erros[c]}/{total[c]}" for c in CATEGORIAS)
    return f"| {nome} | {sum(erros.values())}/{sum(total.values())} | {mantidas}/{positivos} | {cats} |"


def main(args):
    pares = ler("teste-final.jsonl" if "--teste-final" in args else "desenvolvimento.jsonl")
    pt = Vocabulary.load(AQUI / "vocabulario-pt.json")
    if "--sem-cabecalho" not in args:
        print("| Verificador | Falsas aprovações | Paráfrases mantidas | " + " | ".join(CATEGORIAS) + " |")
        print("|---|---|---|" + "|".join("---" for _ in CATEGORIAS) + "|")
    print(linha("kmemo 2.5.0 padrão (inglês)", Guards(), pares))
    print(linha("kmemo 2.5.0 vocabulário pt", Guards(language=pt), pares))
    print(linha("kmemo 2.5.0 vocabulário pt + short-questions", Guards("short-questions", language=pt), pares))


if __name__ == "__main__":
    main(sys.argv[1:])
