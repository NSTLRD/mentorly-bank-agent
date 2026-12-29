import { Component, input, output, signal } from '@angular/core';
import { FormField, FormRoot, form, validate } from '@angular/forms/signals';

@Component({
  selector: 'app-message-form',
  imports: [FormField, FormRoot],
  templateUrl: './message-form.html',
  styleUrl: './message-form.css',
})
export class MessageForm {
  readonly busy = input(false);
  readonly sent = output<string>();

  private readonly draft = signal({ message: '' });

  protected readonly messageForm = form(
    this.draft,
    (path) => {
      validate(path.message, ({ value }) => (value().trim() ? undefined : { kind: 'blank' }));
    },
    { submission: { action: async () => this.submit() } },
  );

  focus(): void {
    this.messageForm.message().focusBoundControl();
  }

  private submit(): void {
    if (this.busy()) {
      return;
    }
    this.sent.emit(this.draft().message.trim());
    this.draft.set({ message: '' });
  }
}
