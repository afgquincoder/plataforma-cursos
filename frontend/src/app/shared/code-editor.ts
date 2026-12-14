import { Component, ElementRef, OnDestroy, effect, inject, input, output, untracked } from '@angular/core';
import { indentWithTab } from '@codemirror/commands';
import { java } from '@codemirror/lang-java';
import { javascript } from '@codemirror/lang-javascript';
import { EditorState, Extension } from '@codemirror/state';
import { oneDark } from '@codemirror/theme-one-dark';
import { EditorView, keymap } from '@codemirror/view';
import { basicSetup } from 'codemirror';

/** Editor de código basado en CodeMirror 6 (el mismo motor que usan muchos IDE web). */
@Component({
  selector: 'app-code-editor',
  template: '',
  host: { class: 'block overflow-hidden' },
})
export class CodeEditor implements OnDestroy {
  readonly value = input('');
  readonly language = input<string>('java');
  readonly minHeight = input('220px');
  readonly valueChange = output<string>();

  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private view?: EditorView;

  constructor() {
    effect(() => {
      const lang = this.language();
      const minHeight = this.minHeight();
      untracked(() => this.create(lang, minHeight));
    });
    effect(() => {
      const value = this.value();
      if (this.view && value !== this.view.state.doc.toString()) {
        this.view.dispatch({ changes: { from: 0, to: this.view.state.doc.length, insert: value } });
      }
    });
  }

  private create(lang: string, minHeight: string): void {
    this.view?.destroy();
    const extensions: Extension[] = [
      basicSetup,
      keymap.of([indentWithTab]),
      oneDark,
      EditorView.theme({ '&': { minHeight }, '.cm-scroller': { fontFamily: 'JetBrains Mono, monospace', minHeight } }),
      EditorView.updateListener.of((u) => {
        if (u.docChanged) this.valueChange.emit(u.state.doc.toString());
      }),
    ];
    if (lang === 'java') extensions.push(java());
    if (lang === 'javascript' || lang === 'typescript') extensions.push(javascript({ typescript: lang === 'typescript' }));
    this.view = new EditorView({
      state: EditorState.create({ doc: untracked(this.value), extensions }),
      parent: this.host.nativeElement,
    });
  }

  ngOnDestroy(): void {
    this.view?.destroy();
  }
}
