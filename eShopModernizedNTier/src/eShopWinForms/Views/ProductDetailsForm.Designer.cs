namespace eShopWinForms
{
    partial class ProductDetailsForm
    {
        /// <summary>
        /// Required designer variable.
        /// </summary>
        private System.ComponentModel.IContainer components = null;

        /// <summary>
        /// Clean up any resources being used.
        /// </summary>
        /// <param name="disposing">true if managed resources should be disposed; otherwise, false.</param>
        protected override void Dispose(bool disposing)
        {
            if (disposing && (components != null))
            {
                components.Dispose();
            }
            base.Dispose(disposing);
        }

        #region Windows Form Designer generated code

        /// <summary>
        /// Required method for Designer support - do not modify
        /// the contents of this method with the code editor.
        /// </summary>
        private void InitializeComponent()
        {
            this.pictureBox = new System.Windows.Forms.PictureBox();
            this.idLabel = new System.Windows.Forms.Label();
            this.nameLabel = new System.Windows.Forms.Label();
            this.descriptionLabel = new System.Windows.Forms.Label();
            this.priceLabel = new System.Windows.Forms.Label();
            this.brandLabel = new System.Windows.Forms.Label();
            this.typeLabel = new System.Windows.Forms.Label();
            this.stockLabel = new System.Windows.Forms.Label();
            this.idValue = new System.Windows.Forms.Label();
            this.nameInput = new System.Windows.Forms.TextBox();
            this.descriptionInput = new System.Windows.Forms.TextBox();
            this.priceInput = new System.Windows.Forms.TextBox();
            this.brandValue = new System.Windows.Forms.Label();
            this.typeValue = new System.Windows.Forms.Label();
            this.stockValue = new System.Windows.Forms.Label();
            this.modeLabel = new System.Windows.Forms.Label();
            this.editButton = new System.Windows.Forms.Button();
            this.saveButton = new System.Windows.Forms.Button();
            this.closeButton = new System.Windows.Forms.Button();
            ((System.ComponentModel.ISupportInitialize)(this.pictureBox)).BeginInit();
            this.SuspendLayout();
            // 
            // pictureBox
            // 
            this.pictureBox.Location = new System.Drawing.Point(12, 12);
            this.pictureBox.Size = new System.Drawing.Size(256, 144);
            this.pictureBox.SizeMode = System.Windows.Forms.PictureBoxSizeMode.Zoom;
            this.pictureBox.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.pictureBox.TabStop = false;
            this.pictureBox.Name = "pictureBox";
            // 
            // idLabel
            // 
            this.idLabel.AutoSize = true;
            this.idLabel.Location = new System.Drawing.Point(284, 15);
            this.idLabel.Text = "Id";
            this.idLabel.Name = "idLabel";
            // 
            // nameLabel
            // 
            this.nameLabel.AutoSize = true;
            this.nameLabel.Location = new System.Drawing.Point(284, 45);
            this.nameLabel.Text = "Name";
            this.nameLabel.Name = "nameLabel";
            // 
            // descriptionLabel
            // 
            this.descriptionLabel.AutoSize = true;
            this.descriptionLabel.Location = new System.Drawing.Point(284, 75);
            this.descriptionLabel.Text = "Description";
            this.descriptionLabel.Name = "descriptionLabel";
            // 
            // priceLabel
            // 
            this.priceLabel.AutoSize = true;
            this.priceLabel.Location = new System.Drawing.Point(284, 135);
            this.priceLabel.Text = "Price ($)";
            this.priceLabel.Name = "priceLabel";
            // 
            // brandLabel
            // 
            this.brandLabel.AutoSize = true;
            this.brandLabel.Location = new System.Drawing.Point(284, 165);
            this.brandLabel.Text = "Brand";
            this.brandLabel.Name = "brandLabel";
            // 
            // typeLabel
            // 
            this.typeLabel.AutoSize = true;
            this.typeLabel.Location = new System.Drawing.Point(284, 191);
            this.typeLabel.Text = "Type";
            this.typeLabel.Name = "typeLabel";
            // 
            // stockLabel
            // 
            this.stockLabel.AutoSize = true;
            this.stockLabel.Location = new System.Drawing.Point(284, 217);
            this.stockLabel.Text = "Stock today";
            this.stockLabel.Name = "stockLabel";
            // 
            // idValue
            // 
            this.idValue.AutoSize = true;
            this.idValue.Location = new System.Drawing.Point(370, 15);
            this.idValue.Font = new System.Drawing.Font("Segoe UI", 9F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.idValue.Name = "idValue";
            // 
            // nameInput
            // 
            this.nameInput.Location = new System.Drawing.Point(370, 42);
            this.nameInput.Size = new System.Drawing.Size(290, 23);
            this.nameInput.TabIndex = 0;
            this.nameInput.Name = "nameInput";
            // 
            // descriptionInput
            // 
            this.descriptionInput.Location = new System.Drawing.Point(370, 72);
            this.descriptionInput.Size = new System.Drawing.Size(290, 52);
            this.descriptionInput.Multiline = true;
            this.descriptionInput.TabIndex = 1;
            this.descriptionInput.Name = "descriptionInput";
            // 
            // priceInput
            // 
            this.priceInput.Location = new System.Drawing.Point(370, 132);
            this.priceInput.Size = new System.Drawing.Size(100, 23);
            this.priceInput.TabIndex = 2;
            this.priceInput.Name = "priceInput";
            // 
            // brandValue
            // 
            this.brandValue.AutoSize = true;
            this.brandValue.Location = new System.Drawing.Point(370, 165);
            this.brandValue.Name = "brandValue";
            // 
            // typeValue
            // 
            this.typeValue.AutoSize = true;
            this.typeValue.Location = new System.Drawing.Point(370, 191);
            this.typeValue.Name = "typeValue";
            // 
            // stockValue
            // 
            this.stockValue.AutoSize = true;
            this.stockValue.Location = new System.Drawing.Point(370, 217);
            this.stockValue.Font = new System.Drawing.Font("Segoe UI", 9F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.stockValue.Name = "stockValue";
            // 
            // modeLabel
            // 
            this.modeLabel.AutoSize = true;
            this.modeLabel.Location = new System.Drawing.Point(12, 170);
            this.modeLabel.MaximumSize = new System.Drawing.Size(256, 0);
            this.modeLabel.Name = "modeLabel";
            // 
            // editButton
            // 
            this.editButton.Location = new System.Drawing.Point(404, 252);
            this.editButton.Size = new System.Drawing.Size(80, 28);
            this.editButton.TabIndex = 3;
            this.editButton.Text = "Edit";
            this.editButton.UseVisualStyleBackColor = true;
            this.editButton.Click += new System.EventHandler(this.editButton_Click);
            this.editButton.Name = "editButton";
            // 
            // saveButton
            // 
            this.saveButton.Location = new System.Drawing.Point(492, 252);
            this.saveButton.Size = new System.Drawing.Size(80, 28);
            this.saveButton.TabIndex = 4;
            this.saveButton.Text = "Save";
            this.saveButton.UseVisualStyleBackColor = true;
            this.saveButton.Click += new System.EventHandler(this.saveButton_Click);
            this.saveButton.Name = "saveButton";
            // 
            // closeButton
            // 
            this.closeButton.Location = new System.Drawing.Point(580, 252);
            this.closeButton.Size = new System.Drawing.Size(80, 28);
            this.closeButton.TabIndex = 5;
            this.closeButton.Text = "Close";
            this.closeButton.DialogResult = System.Windows.Forms.DialogResult.Cancel;
            this.closeButton.UseVisualStyleBackColor = true;
            this.closeButton.Name = "closeButton";
            // 
            // ProductDetailsForm
            // 
            this.AcceptButton = this.saveButton;
            this.AutoScaleDimensions = new System.Drawing.SizeF(96F, 96F);
            this.AutoScaleMode = System.Windows.Forms.AutoScaleMode.Dpi;
            this.CancelButton = this.closeButton;
            this.ClientSize = new System.Drawing.Size(676, 294);
            this.Controls.Add(this.pictureBox);
            this.Controls.Add(this.idLabel);
            this.Controls.Add(this.nameLabel);
            this.Controls.Add(this.descriptionLabel);
            this.Controls.Add(this.priceLabel);
            this.Controls.Add(this.brandLabel);
            this.Controls.Add(this.typeLabel);
            this.Controls.Add(this.stockLabel);
            this.Controls.Add(this.idValue);
            this.Controls.Add(this.nameInput);
            this.Controls.Add(this.descriptionInput);
            this.Controls.Add(this.priceInput);
            this.Controls.Add(this.brandValue);
            this.Controls.Add(this.typeValue);
            this.Controls.Add(this.stockValue);
            this.Controls.Add(this.modeLabel);
            this.Controls.Add(this.editButton);
            this.Controls.Add(this.saveButton);
            this.Controls.Add(this.closeButton);
            this.Font = new System.Drawing.Font("Segoe UI", 9F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.FormBorderStyle = System.Windows.Forms.FormBorderStyle.FixedDialog;
            this.MaximizeBox = false;
            this.MinimizeBox = false;
            this.Name = "ProductDetailsForm";
            this.ShowInTaskbar = false;
            this.StartPosition = System.Windows.Forms.FormStartPosition.CenterParent;
            this.Text = "Product details";
            ((System.ComponentModel.ISupportInitialize)(this.pictureBox)).EndInit();
            this.ResumeLayout(false);
            this.PerformLayout();

        }

        #endregion

        private System.Windows.Forms.PictureBox pictureBox;
        private System.Windows.Forms.Label idLabel;
        private System.Windows.Forms.Label nameLabel;
        private System.Windows.Forms.Label descriptionLabel;
        private System.Windows.Forms.Label priceLabel;
        private System.Windows.Forms.Label brandLabel;
        private System.Windows.Forms.Label typeLabel;
        private System.Windows.Forms.Label stockLabel;
        private System.Windows.Forms.Label idValue;
        private System.Windows.Forms.TextBox nameInput;
        private System.Windows.Forms.TextBox descriptionInput;
        private System.Windows.Forms.TextBox priceInput;
        private System.Windows.Forms.Label brandValue;
        private System.Windows.Forms.Label typeValue;
        private System.Windows.Forms.Label stockValue;
        private System.Windows.Forms.Label modeLabel;
        private System.Windows.Forms.Button editButton;
        private System.Windows.Forms.Button saveButton;
        private System.Windows.Forms.Button closeButton;
    }
}
